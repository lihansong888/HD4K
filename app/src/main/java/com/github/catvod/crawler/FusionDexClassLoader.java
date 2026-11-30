package com.github.catvod.crawler;

import dalvik.system.DexClassLoader;

/**
 * 加载爬虫 JAR 用的类加载器。
 * 有些 JAR 自带的 com.github.catvod.spider.Init 不完整（缺少 execute、getActivity 等），
 * 依赖宿主软件提供。这种情况下改用本软件内置的 Init；JAR 自带的 Init 完整时仍然用它自己的。
 */
class FusionDexClassLoader extends DexClassLoader {

    private static final String INIT = "com.github.catvod.spider.Init";

    private volatile Boolean useOwnInit;

    FusionDexClassLoader(String dexPath, String optimizedDirectory, String librarySearchPath, ClassLoader parent) {
        super(dexPath, optimizedDirectory, librarySearchPath, parent);
    }

    @Override
    protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
        if (!INIT.equals(name)) return super.loadClass(name, resolve);
        synchronized (getClassLoadingLock(name)) {
            Class<?> own = findLoadedClass(name);
            if (own == null && useOwnInit == null) {
                try {
                    own = findClass(name);
                } catch (ClassNotFoundException e) {
                    own = null;
                }
            }
            if (useOwnInit == null) useOwnInit = own != null && isComplete(own);
            if (useOwnInit) {
                if (own == null) own = findClass(name);
                return own;
            }
            return getParent().loadClass(name);
        }
    }

    private static boolean isComplete(Class<?> init) {
        try {
            java.lang.reflect.Method[] methods = init.getDeclaredMethods();
            for (java.lang.reflect.Method m : methods) {
                if ("execute".equals(m.getName())) return true;
            }
            return methods.length >= 8;
        } catch (Throwable e) {
            return true;
        }
    }
}
