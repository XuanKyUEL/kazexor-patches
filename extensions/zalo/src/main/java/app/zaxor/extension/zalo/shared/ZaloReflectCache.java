/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/zalo/src/main/java/app/zaxor/extension/zalo/shared/ZaloReflectCache.java
// Java / Android API 26+ / Lock-free ConcurrentHashMap reflection handle cache with negative-lookup sentinels

package app.zaxor.extension.zalo.shared;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Lock-free reflection handle cache for Zalo X0R hot runtime paths.
 *
 * <p>Eliminates repeated {@code Class.forName}, superclass {@code getDeclaredField}/{@code getDeclaredMethod}
 * walks, and {@code setAccessible(true)} allocations across UI rendering, locale resolution, and
 * context-menu building. Missing symbols are cached using sentinel markers so absent obfuscated
 * members never trigger repeated exception allocation storms.
 */
public final class ZaloReflectCache {

    private static final Object MISSING = new Object();

    private static final ConcurrentHashMap<String, Object> CLASS_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Object> FIELD_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Object> PUBLIC_FIELD_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Object> METHOD_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Object> PUBLIC_METHOD_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Object> CTOR_CACHE = new ConcurrentHashMap<>();

    private ZaloReflectCache() {
    }

    /** Resolves and caches a class by name using the given ClassLoader (or default Class.forName when null). */
    public static Class<?> findClass(ClassLoader loader, String className) {
        if (className == null || className.isEmpty()) {
            return null;
        }
        String key = loaderKey(loader) + '|' + className;
        Object cached = CLASS_CACHE.get(key);
        if (cached != null) {
            return cached == MISSING ? null : (Class<?>) cached;
        }
        Class<?> resolved = null;
        try {
            resolved = loader != null
                    ? Class.forName(className, false, loader)
                    : Class.forName(className);
        } catch (Throwable ignored) {
            resolved = null;
        }
        CLASS_CACHE.putIfAbsent(key, resolved != null ? resolved : MISSING);
        return resolved;
    }

    /** Resolves a class using the current extension classloader. */
    public static Class<?> findClass(String className) {
        return findClass(null, className);
    }

    /**
     * Walks {@code cls} and its superclasses once to locate a declared field by name, sets it
     * accessible, and caches the result (including negative misses).
     */
    public static Field findField(Class<?> cls, String name) {
        if (cls == null || name == null || name.isEmpty()) {
            return null;
        }
        String key = classKey(cls) + '#' + name;
        Object cached = FIELD_CACHE.get(key);
        if (cached != null) {
            return cached == MISSING ? null : (Field) cached;
        }
        Field resolved = null;
        for (Class<?> cur = cls; cur != null && cur != Object.class; cur = cur.getSuperclass()) {
            try {
                Field f = cur.getDeclaredField(name);
                f.setAccessible(true);
                resolved = f;
                break;
            } catch (NoSuchFieldException ignored) {
            } catch (Throwable ignored) {
                break;
            }
        }
        FIELD_CACHE.putIfAbsent(key, resolved != null ? resolved : MISSING);
        return resolved;
    }

    /** Resolves and caches a public (possibly inherited/interface) field via {@link Class#getField(String)}. */
    public static Field findPublicField(Class<?> cls, String name) {
        if (cls == null || name == null || name.isEmpty()) {
            return null;
        }
        String key = classKey(cls) + '#' + name;
        Object cached = PUBLIC_FIELD_CACHE.get(key);
        if (cached != null) {
            return cached == MISSING ? null : (Field) cached;
        }
        Field resolved = null;
        try {
            resolved = cls.getField(name);
        } catch (Throwable ignored) {
            resolved = null;
        }
        PUBLIC_FIELD_CACHE.putIfAbsent(key, resolved != null ? resolved : MISSING);
        return resolved;
    }

    /**
     * Walks {@code cls} and its superclasses once to locate a declared method matching {@code name}
     * and {@code paramTypes}, sets it accessible, and caches the handle.
     */
    public static Method findMethod(Class<?> cls, String name, Class<?>... paramTypes) {
        if (cls == null || name == null || name.isEmpty()) {
            return null;
        }
        String key = memberKey(cls, name, paramTypes);
        Object cached = METHOD_CACHE.get(key);
        if (cached != null) {
            return cached == MISSING ? null : (Method) cached;
        }
        Method resolved = null;
        for (Class<?> cur = cls; cur != null; cur = cur.getSuperclass()) {
            try {
                Method m = cur.getDeclaredMethod(name, paramTypes);
                m.setAccessible(true);
                resolved = m;
                break;
            } catch (NoSuchMethodException ignored) {
            } catch (Throwable ignored) {
                break;
            }
        }
        METHOD_CACHE.putIfAbsent(key, resolved != null ? resolved : MISSING);
        return resolved;
    }

    /** Resolves and caches a public method via {@link Class#getMethod(String, Class[])}. */
    public static Method findPublicMethod(Class<?> cls, String name, Class<?>... paramTypes) {
        if (cls == null || name == null || name.isEmpty()) {
            return null;
        }
        String key = memberKey(cls, name, paramTypes);
        Object cached = PUBLIC_METHOD_CACHE.get(key);
        if (cached != null) {
            return cached == MISSING ? null : (Method) cached;
        }
        Method resolved = null;
        try {
            resolved = cls.getMethod(name, paramTypes);
        } catch (Throwable ignored) {
            resolved = null;
        }
        PUBLIC_METHOD_CACHE.putIfAbsent(key, resolved != null ? resolved : MISSING);
        return resolved;
    }

    /** Resolves and caches a declared constructor with {@code setAccessible(true)}. */
    public static Constructor<?> findConstructor(Class<?> cls, Class<?>... paramTypes) {
        if (cls == null) {
            return null;
        }
        String key = memberKey(cls, "<init>", paramTypes);
        Object cached = CTOR_CACHE.get(key);
        if (cached != null) {
            return cached == MISSING ? null : (Constructor<?>) cached;
        }
        Constructor<?> resolved = null;
        try {
            Constructor<?> c = cls.getDeclaredConstructor(paramTypes);
            c.setAccessible(true);
            resolved = c;
        } catch (Throwable ignored) {
            resolved = null;
        }
        CTOR_CACHE.putIfAbsent(key, resolved != null ? resolved : MISSING);
        return resolved;
    }

    /** Convenience helper: reads a declared field value (or returns null on any error/miss). */
    public static Object readField(Object target, String name) {
        if (target == null) {
            return null;
        }
        Field f = findField(target.getClass(), name);
        if (f == null) {
            return null;
        }
        try {
            return f.get(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Clears all cached handles (intended strictly for unit tests). */
    static void clearForTest() {
        CLASS_CACHE.clear();
        FIELD_CACHE.clear();
        PUBLIC_FIELD_CACHE.clear();
        METHOD_CACHE.clear();
        PUBLIC_METHOD_CACHE.clear();
        CTOR_CACHE.clear();
    }

    static int cachedEntryCountForTest() {
        return CLASS_CACHE.size()
                + FIELD_CACHE.size()
                + PUBLIC_FIELD_CACHE.size()
                + METHOD_CACHE.size()
                + PUBLIC_METHOD_CACHE.size()
                + CTOR_CACHE.size();
    }

    private static String loaderKey(ClassLoader loader) {
        return loader == null ? "sys" : Integer.toHexString(System.identityHashCode(loader));
    }

    private static String classKey(Class<?> cls) {
        return Integer.toHexString(System.identityHashCode(cls)) + ':' + cls.getName();
    }

    private static String memberKey(Class<?> cls, String name, Class<?>[] params) {
        StringBuilder sb = new StringBuilder(64);
        sb.append(classKey(cls)).append('#').append(name);
        if (params != null && params.length > 0) {
            sb.append('(');
            for (int i = 0; i < params.length; i++) {
                if (i > 0) sb.append(',');
                sb.append(params[i] != null ? params[i].getName() : "null");
            }
            sb.append(')');
        }
        return sb.toString();
    }
}
