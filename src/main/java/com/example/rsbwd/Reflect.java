package com.example.rsbwd;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * เรียกเมธอดของ Recruits / Superb Warfare / SBW NPC Squads ด้วยชื่อ (reflection)
 * เพื่อให้ build ได้โดยไม่ต้องมี jar ของมอดเหล่านั้นตอนคอมไพล์
 */
final class Reflect {
    private static final Map<String, Method> CACHE = new ConcurrentHashMap<>();

    private Reflect() {}

    static Object call(Object target, String name, Object... args) {
        if (target == null) return null;
        try {
            Class<?> c = target.getClass();
            String key = c.getName() + "#" + name + "/" + args.length;
            Method m = CACHE.get(key);
            if (m == null) {
                m = find(c, name, args.length);
                if (m == null) return null;
                CACHE.put(key, m);
            }
            return m.invoke(target, args);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Method find(Class<?> c, String name, int argCount) {
        for (Method m : c.getMethods()) {
            if (m.getName().equals(name) && m.getParameterCount() == argCount
                    && !m.isBridge() && !m.isSynthetic()) {
                return m;
            }
        }
        for (Class<?> k = c; k != null; k = k.getSuperclass()) {
            for (Method m : k.getDeclaredMethods()) {
                if (m.getName().equals(name) && m.getParameterCount() == argCount
                        && !m.isBridge() && !m.isSynthetic()) {
                    try {
                        m.setAccessible(true);
                    } catch (Throwable t) {
                        return null;
                    }
                    return m;
                }
            }
        }
        return null;
    }

    static boolean isInstance(Object o, String className) {
        if (o == null) return false;
        for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass()) {
            if (c.getName().equals(className)) return true;
        }
        return false;
    }

    /** พอร์ต Vehicles ของ SBW NPC Squads (ตัวที่มี driveToward / reverse / release) */
    static Object vehiclesPort() {
        try {
            ClassLoader cl = Reflect.class.getClassLoader();
            Class<?> ports = Class.forName("com.sbwnpc.squad.domain.port.Ports", true, cl);
            Object instance = ports.getField("INSTANCE").get(null);
            return call(instance, "getVehicles");
        } catch (Throwable t) {
            return null;
        }
    }
}
