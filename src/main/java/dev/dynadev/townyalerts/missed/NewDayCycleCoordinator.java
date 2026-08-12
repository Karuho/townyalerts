package dev.dynadev.townyalerts.missed;
import java.time.Instant; import java.util.*;
public final class NewDayCycleCoordinator {private static final long TOLERANCE=120_000;private final Deque<Long> normal=new ArrayDeque<>();public synchronized void markNormal(Instant time){normal.addLast(time.toEpochMilli());while(normal.size()>16)normal.removeFirst();}public synchronized boolean hasNormalNear(Instant expected){long e=expected.toEpochMilli();return normal.stream().anyMatch(v->Math.abs(v-e)<=TOLERANCE);}public long toleranceMillis(){return TOLERANCE;}}
