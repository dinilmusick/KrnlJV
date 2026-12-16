package com.dinilmusick.ultrstarmada.krnljv;
import com.dinilmusick.ultrstarmada.gutjv.GutContracts;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.*;
public class ServiceRuntime {
    public enum LifecycleState { CREATED, INITIALIZING, RUNNING, STOPPING, STOPPED, FAILED }
    public record ServiceDescriptor(String id, String version, String protocol, Set<String> capabilities) {}
    public final String id = GutContracts.generateId("krnl");
    private final Map<String, ServiceDescriptor> services = new ConcurrentHashMap<>();
    private final Map<String, Object> stateStore = new ConcurrentHashMap<>();
    private final Map<String, List<Consumer<Object>>> bus = new ConcurrentHashMap<>();
    private final Map<String, List<Function<Object, Object>>> channels = new ConcurrentHashMap<>();
    private LifecycleState lifecycle = LifecycleState.CREATED;
    public LifecycleState getLifecycle() { return lifecycle; }
    public void on(String topic, Consumer<Object> h) { bus.computeIfAbsent(topic, k -> new ArrayList<>()).add(h); }
    public void emit(String topic, Object payload) { for (var h : bus.getOrDefault(topic, List.of())) h.accept(payload); }
    public void register(ServiceDescriptor d) { GutContracts.Semver.parse(d.version()); services.put(d.id(), d); }
    public List<ServiceDescriptor> discover(String cap) { return services.values().stream().filter(s -> cap == null || s.capabilities().contains(cap)).toList(); }
    public void setState(String k, Object v) { stateStore.put(k, v); }
    public Object getState(String k) { return stateStore.get(k); }
    public void bind(String ch, Function<Object, Object> fn) { channels.computeIfAbsent(ch, k -> new ArrayList<>()).add(fn); }
    public List<Object> send(String ch, Object msg) { return channels.getOrDefault(ch, List.of()).stream().map(f -> f.apply(msg)).toList(); }
    public void start() { lifecycle = LifecycleState.INITIALIZING; emit("lifecycle", lifecycle); lifecycle = LifecycleState.RUNNING; emit("lifecycle", lifecycle); }
    public void stop() { lifecycle = LifecycleState.STOPPING; emit("lifecycle", lifecycle); lifecycle = LifecycleState.STOPPED; emit("lifecycle", lifecycle); }
}
