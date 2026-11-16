package io.github.xrickastley.sevenelements.util.serialization;

import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

import org.slf4j.Logger;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapLike;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.util.serialization.DataWriteView.TypedListView;
import io.github.xrickastley.sevenelements.util.serialization.parser.DynamicParser;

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
}
