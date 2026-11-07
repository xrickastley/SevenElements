
import { Consumer, Function } from "./FunctionTypes";

abstract class Either<L, R> {
	public static left<L>(value: L): Either<L, any> {
		return new Left(value);
	}

	public static right<R>(value: R): Either<any, R> {
		return new Right(value);
	}

	public abstract mapBoth<L2, R2>(f1: Function<L, L2>, f2: Function<R, R2>): Either<L2, R2>;

	public abstract map<T>(l: Function<L, T>, r: Function<R, T>): T;

	public abstract ifLeft(consumer: Consumer<L>): this;

	public abstract ifRight(consumer: Consumer<R>): this;

	public abstract left(): L | null;

	public abstract right(): R | null;

	public mapLeft<L2>(l: Function<L, L2>): Either<L2, R> {
		return this.map(o => Either.left(l(o)), Either.right);
	}

	public mapRight<R2>(r: Function<R, R2>): Either<L, R2> {
		return this.map(Either.left, o => Either.right(r(o)));
	}

	public swap(): Either<R, L> {
		return this.map(Either.right, Either.left);
	}

	public unwrap(): L | R {
		return this.map<L | R>(o => o, o => o);
	}
}

class Left<L, R> extends Either<L, R> {
	private readonly value: L;

	public constructor(value: L) {
		super();

		this.value = value;
	}

	public override mapBoth<L2, R2>(f1: Function<L, L2>): Either<L2, R2> {
		return new Left(f1(this.value));
	}

	public override map<T>(l: Function<L, T>): T {
		return l(this.value);
	}

	public override ifLeft(consumer: Consumer<L>): this {
		consumer(this.value);

		return this;
	}

	public override ifRight(): this {
		return this;
	}

	public override left(): L | null {
		return this.value;
	}

	public override right(): R | null {
		return null;
	}
}

class Right<L, R> extends Either<L, R> {
	private readonly value: R;

	public constructor(value: R) {
		super();

		this.value = value;
	}

	public override mapBoth<L2, R2>(_f1: Function<L, L2>, f2: Function<R, R2>): Either<L2, R2> {
		return new Right(f2(this.value));
	}

	public override map<T>(_l: Function<L, T>, r: Function<R, T>): T {
		return r(this.value);
	}

	public override ifLeft(): this {
		return this;
	}

	public override ifRight(consumer: Consumer<R>): this {
		consumer(this.value);

		return this;
	}

	public override left(): L | null {
		return null;
	}

	public override right(): R | null {
		return this.value;
	}
}

export default Either;