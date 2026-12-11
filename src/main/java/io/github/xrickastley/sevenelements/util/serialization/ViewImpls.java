package io.github.xrickastley.sevenelements.util.serialization;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapLike;

import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import org.slf4j.Logger;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.util.serialization.DataWriteView.TypedListView;
import io.github.xrickastley.sevenelements.util.serialization.parser.DynamicParser;

import net.minecraft.world.level.storage.ValueInput.TypedInputList;
import net.minecraft.world.level.storage.ValueInput.ValueInputList;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class ViewImpls {
	static class StreamListViewImpl<T> implements DataReadView.ListView<T> {
		private final Supplier<Stream<T>> streamSupplier;

		StreamListViewImpl(Supplier<Stream<T>> streamSupplier) {
			this.streamSupplier = streamSupplier;
		}

		@Override
		public boolean isEmpty() {
			return this.streamSupplier.get().findFirst().isPresent();
		}

		@Override
		public Stream<T> stream() {
			return this.streamSupplier.get();
		}

		@Override
		public Iterator<T> iterator() {
			return this.streamSupplier.get().iterator();
		}
	}

	static class MapLikeReadViewImpl<T> implements DataReadView {
		private static final Logger LOGGER = SevenElements.sublogger();

		private final MapLike<T> mapLike;
		private final Function<T, DataReadView> readViewCreator;
		private final DynamicOps<T> ops;
		private final DynamicParser<T> parser;

		MapLikeReadViewImpl(MapLike<T> mapLike, ReadViewCreator<T> readViewCreator, DynamicOps<T> ops, DynamicParser<T> parser) {
			this(
				mapLike,
				readViewCreator.withArguments(ops, parser),
				ops,
				parser
			);
		}

		private MapLikeReadViewImpl(MapLike<T> mapLike, Function<T, DataReadView> readViewCreator, DynamicOps<T> ops, DynamicParser<T> parser) {
			this.mapLike = mapLike;
			this.readViewCreator = readViewCreator;
			this.ops = ops;
			this.parser = parser;
		}

		private <A> Optional<A> baseGet(String key, Codec<A> codec) {
			return codec
				.parse(this.ops, mapLike.get(key))
				.resultOrPartial(LOGGER::error);
		}

		@Override
		public boolean contains(String key) {
			return mapLike.get(key) != null;
		}

		@Override
		public <A> A get(String key, Codec<A> codec) {
			return this
				.baseGet(key, codec)
				.orElseThrow(() -> new DataException("Expected valid value for required field: " + key));
		}

		@Override
		public <A> Optional<A> getOptional(String key, Codec<A> codec) {
			return this.contains(key)
				? this.baseGet(key, codec)
				: Optional.empty();
		}

		@Override
		public ListView<DataReadView> getList(String key) {
			return ListView.ofStream(
				() -> this.ops
					.getStream(this.ops.createString(key))
					.resultOrPartial(LOGGER::error)
					.orElseGet(Stream::empty)
					.map(this.readViewCreator)
			);
		}

		@Override
		public <A> ListView<A> getTypedList(String key, Codec<A> codec) {
			return ListView.ofStream(
				() -> this.ops
					.getStream(this.ops.createString(key))
					.resultOrPartial(LOGGER::error)
					.orElseGet(Stream::empty)
					.map(e ->
						codec
							.parse(this.ops, e)
							.resultOrPartial(LOGGER::error)
							.orElseThrow()
					)
			);
		}

		@Override
		public DataReadView getObject(String key) {
			return new MapLikeReadViewImpl<T>(
				this.ops
					.getMap(this.ops.createString(key))
					.resultOrPartial(LOGGER::error)
					.orElseGet(() -> MapLike.forMap(Map.of(), this.ops)),
				this.readViewCreator,
				this.ops,
				this.parser
			);
		}
	}

	static class AbstractListViewImpl<T> implements DataWriteView.ListView {
		final T list;
		final DynamicOps<T> ops;
		final DynamicParser<T> parser;
		final Function<T, DataWriteView> writeViewCreator;

		AbstractListViewImpl(T list, DynamicOps<T> ops, DynamicParser<T> parser, Function<T, DataWriteView> writeViewCreator) {
			this.list = list;
			this.ops = ops;
			this.parser = parser;
			this.writeViewCreator = writeViewCreator;
		}

		@Override
		public boolean isEmpty() {
			return this.parser.isEmpty(this.list);
		}

		@Override
		public DataWriteView addElement() {
			final T object = this.ops.emptyMap();

			this.parser.addElement(this.list, object);

			return this.writeViewCreator.apply(object);
		}
	}

	static class AbstractTypedListViewImpl<T, A> implements TypedListView<A> {
		private static final Logger LOGGER = SevenElements.sublogger();

		final T list;
		final Codec<A> codec;
		final DynamicOps<T> ops;
		final DynamicParser<T> parser;
		final Function<T, DataWriteView> writeViewCreator;

		AbstractTypedListViewImpl(T list, Codec<A> codec, DynamicOps<T> ops, DynamicParser<T> parser, Function<T, DataWriteView> writeViewCreator) {
			this.list = list;
			this.codec = codec;
			this.ops = ops;
			this.parser = parser;
			this.writeViewCreator = writeViewCreator;
		}

		@Override
		public boolean isEmpty() {
			return this.parser.isEmpty(this.list);
		}

		@Override
		public void add(A value) {
			this.parser.addElement(
				this.list,
				this.codec
					.encodeStart(this.ops, value)
					.resultOrPartial(LOGGER::info)
					.get()
			);
		}
	}

	static class WrappedReadView implements DataReadView {
		private final ValueInput readView;

		WrappedReadView(final ValueInput readView) {
			this.readView = readView;
		}

		@Override
		public boolean contains(String key) {
			return this.readView.read(key, Codec.PASSTHROUGH).isPresent();
		}

		@Override
		public <A> A get(String key, Codec<A> codec) {
			return this.readView
				.read(key, codec)
				.orElseThrow(() -> new DataException("Expected valid value for required field: " + key));
		}

		@Override
		public <A> Optional<A> getOptional(String key, Codec<A> codec) {
			return this.contains(key)
				? this.readView.read(key, codec)
				: Optional.empty();
		}

		@Override
		public ListView<DataReadView> getList(String key) {
			final ValueInputList listReadView = this.readView.childrenListOrEmpty(key);

			return new ListView<DataReadView>() {
				@Override
				public Iterator<DataReadView> iterator() {
					return this.stream().iterator();
				}

				@Override
				public boolean isEmpty() {
					return listReadView.isEmpty();
				}

				@Override
				public Stream<DataReadView> stream() {
					return StreamSupport
						.stream(Spliterators.spliteratorUnknownSize(listReadView.iterator(), Spliterator.NONNULL), false)
						.map(WrappedReadView::new);
				}
			};
		}

		@Override
		public <A> ListView<A> getTypedList(String key, Codec<A> codec) {
			final TypedInputList<A> typedListReadView = this.readView.listOrEmpty(key, codec);

			return new ListView<A>() {
				@Override
				public Iterator<A> iterator() {
					return typedListReadView.iterator();
				}

				@Override
				public boolean isEmpty() {
					return typedListReadView.isEmpty();
				}

				@Override
				public Stream<A> stream() {
					return typedListReadView.stream();
				}
			};
		}

		@Override
		public DataReadView getObject(String key) {
			return new WrappedReadView(readView.childOrEmpty(key));
		}
	}

	static class WrappedWriteView implements DataWriteView {
		private final ValueOutput writeView;

		WrappedWriteView(final ValueOutput writeView) {
			this.writeView = writeView;
		}

		@Override
		public <A> void put(String key, A value, Codec<A> codec) {
			this.writeView.store(key, codec, value);
		}

		@Override
		public <A> void putOptional(String key, Optional<A> value, Codec<A> codec) {
			value.ifPresent(v -> this.put(key, v, codec));
		}

		@Override
		public ListView createList(String key) {
			final ValueOutput.ValueOutputList listView = this.writeView.childrenList(key);

			return new ListView() {
				@Override
				public DataWriteView addElement() {
					return new WrappedWriteView(listView.addChild());
				}

				@Override
				public boolean isEmpty() {
					return listView.isEmpty();
				}
			};
		}

		@Override
		public <A> TypedListView<A> createTypedList(String key, Codec<A> codec) {
			final ValueOutput.TypedOutputList<A> listAppender = this.writeView.list(key, codec);

			return new TypedListView<A>() {
				@Override
				public void add(A value) {
					listAppender.add(value);
				}

				@Override
				public boolean isEmpty() {
					return listAppender.isEmpty();
				}
			};
		}

		@Override
		public DataWriteView createObject(String key) {
			return new WrappedWriteView(this.writeView.child(key));
		}

		@Override
		public void remove(String key) {
			this.writeView.discard(key);
		}
	}
}
