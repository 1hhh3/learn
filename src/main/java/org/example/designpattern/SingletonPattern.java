package org.example.designpattern;

/**
 * 单例模式 - 5种实现方式
 */
public class SingletonPattern {

    // ===== 1. 饿汉式 =====
    static class EagerSingleton {
        private static final EagerSingleton INSTANCE = new EagerSingleton();
        private EagerSingleton() {}
        public static EagerSingleton getInstance() { return INSTANCE; }
    }

    // ===== 2. 懒汉式（线程不安全）=====
    static class LazySingleton {
        private static LazySingleton instance;
        private LazySingleton() {}
        public static LazySingleton getInstance() {
            if (instance == null) {
                instance = new LazySingleton();
            }
            return instance;
        }
    }

    // ===== 3. DCL双重检查锁 =====
    static class DCLSingleton {
        private static volatile DCLSingleton instance;
        private DCLSingleton() {}
        public static DCLSingleton getInstance() {
            if (instance == null) {
                synchronized (DCLSingleton.class) {
                    if (instance == null) {
                        instance = new DCLSingleton();
                    }
                }
            }
            return instance;
        }
    }

    // ===== 4. 静态内部类 =====
    static class InnerClassSingleton {
        private InnerClassSingleton() {}
        private static class Holder {
            static final InnerClassSingleton INSTANCE = new InnerClassSingleton();
        }
        public static InnerClassSingleton getInstance() {
            return Holder.INSTANCE;
        }
    }

    // ===== 5. 枚举单例（推荐）=====
    enum EnumSingleton {
        INSTANCE;
        public void doSomething() {
            System.out.println("枚举单例执行操作");
        }
    }

    public static void main(String[] args) {
        System.out.println("饿汉式: " + (EagerSingleton.getInstance() == EagerSingleton.getInstance()));
        System.out.println("懒汉式: " + (LazySingleton.getInstance() == LazySingleton.getInstance()));
        System.out.println("DCL: " + (DCLSingleton.getInstance() == DCLSingleton.getInstance()));
        System.out.println("内部类: " + (InnerClassSingleton.getInstance() == InnerClassSingleton.getInstance()));
        System.out.println("枚举: " + (EnumSingleton.INSTANCE == EnumSingleton.INSTANCE));
        EnumSingleton.INSTANCE.doSomething();
    }
}
