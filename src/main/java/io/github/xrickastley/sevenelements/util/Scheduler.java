package io.github.xrickastley.sevenelements.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

import io.github.xrickastley.sevenelements.events.TickEvents;

import net.minecraft.world.level.Level;

public final class Scheduler {
	private static final List<Scheduler> INSTANCES = new ArrayList<>();

	private final Level world;
	private final boolean isAutoTicked;
	private final Map<Long, List<ScheduledFunction>> scheduledFunctions;

	private Scheduler(Level world, boolean isAutoTicked) {
		this.world = world;
		this.isAutoTicked = isAutoTicked;
		this.scheduledFunctions = new TreeMap<>();

		Scheduler.INSTANCES.add(this);
	}

	public static Scheduler create(Level world) {
		return new Scheduler(world, true);
	}

	public static Scheduler createManual(Level world) {
		return new Scheduler(world, false);
	}

	private static void tickAll(Level world) {
		Scheduler.INSTANCES
			.stream()
			.filter(Scheduler::isAutoTicked)
			.forEach(Consumers.with(Scheduler::tick, world));
	}

	public void add(long time, Runnable fn) {
		this.add(time, world -> fn.run());
	}

	public void add(long time, ScheduledFunction fn) {
		if (this.world.getGameTime() >= time) {
			fn.run(this.world);

			return;
		}

		this.scheduledFunctions
			.computeIfAbsent(time, t -> new ArrayList<>())
			.add(fn);
	}

	public void addRelative(long time, Runnable fn) {
		this.addRelative(time, world -> fn.run());
	}

	public void addRelative(long time, ScheduledFunction fn) {
		this.add(this.world.getGameTime() + time, fn);
	}

	public void tick(Level world) {
		if (this.isAutoTicked && this.world != world) return;

		Optional
			.ofNullable(this.scheduledFunctions.remove(world.getGameTime()))
			.ifPresent(list -> list.forEach(Consumers.with(ScheduledFunction::run, world)));
	}

	private boolean isAutoTicked() {
		return this.isAutoTicked;
	}

	@FunctionalInterface
	public interface ScheduledFunction {
		public void run(Level world);
	}

	static {
		TickEvents.START_WORLD_TICK.register(Scheduler::tickAll);
	}
}
