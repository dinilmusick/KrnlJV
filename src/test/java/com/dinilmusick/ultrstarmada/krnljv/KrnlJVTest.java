package com.dinilmusick.ultrstarmada.krnljv;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
public class KrnlJVTest {
    @Test void testRuntime() {
        var rt = new ServiceRuntime();
        rt.start();
        assertEquals(ServiceRuntime.LifecycleState.RUNNING, rt.getLifecycle());
        rt.register(new ServiceRuntime.ServiceDescriptor("auth", "1.0.0", "mem", Set.of("oauth")));
        assertEquals(1, rt.discover("oauth").size());
        rt.setState("ready", true);
        assertEquals(true, rt.getState("ready"));
        rt.bind("ping", m -> "pong:" + m);
        assertEquals(List.of("pong:42"), rt.send("ping", 42));
        rt.stop();
        assertEquals(ServiceRuntime.LifecycleState.STOPPED, rt.getLifecycle());
    }
}
