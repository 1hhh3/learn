package org.example.designpattern;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * 代理模式 - 静态代理 + JDK动态代理
 */
public class ProxyPattern {

    // 接口
    interface UserService {
        void addUser(String name);
        String getUser(int id);
    }

    // 真实对象
    static class UserServiceImpl implements UserService {
        @Override
        public void addUser(String name) {
            System.out.println("添加用户: " + name);
        }

        @Override
        public String getUser(int id) {
            System.out.println("查询用户: id=" + id);
            return "User-" + id;
        }
    }

    // ===== 1. 静态代理 =====
    static class UserServiceStaticProxy implements UserService {
        private final UserService target;

        public UserServiceStaticProxy(UserService target) {
            this.target = target;
        }

        @Override
        public void addUser(String name) {
            long start = System.currentTimeMillis();
            System.out.println("[静态代理] 方法开始");
            target.addUser(name);
            System.out.println("[静态代理] 方法结束, 耗时: " + (System.currentTimeMillis() - start) + "ms");
        }

        @Override
        public String getUser(int id) {
            long start = System.currentTimeMillis();
            System.out.println("[静态代理] 方法开始");
            String result = target.getUser(id);
            System.out.println("[静态代理] 方法结束, 耗时: " + (System.currentTimeMillis() - start) + "ms");
            return result;
        }
    }

    // ===== 2. JDK动态代理 =====
    static class DynamicProxyHandler implements InvocationHandler {
        private final Object target;

        public DynamicProxyHandler(Object target) {
            this.target = target;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            long start = System.currentTimeMillis();
            System.out.println("[动态代理] " + method.getName() + " 开始");
            Object result = method.invoke(target, args);
            System.out.println("[动态代理] " + method.getName() + " 结束, 耗时: " + (System.currentTimeMillis() - start) + "ms");
            return result;
        }

        @SuppressWarnings("unchecked")
        public static <T> T createProxy(T target) {
            return (T) Proxy.newProxyInstance(
                    target.getClass().getClassLoader(),
                    target.getClass().getInterfaces(),
                    new DynamicProxyHandler(target)
            );
        }
    }

    public static void main(String[] args) {
        UserService realService = new UserServiceImpl();

        // 静态代理
        System.out.println("===== 静态代理 =====");
        UserService staticProxy = new UserServiceStaticProxy(realService);
        staticProxy.addUser("张三");
        staticProxy.getUser(1);

        // 动态代理
        System.out.println("\n===== JDK动态代理 =====");
        UserService dynamicProxy = DynamicProxyHandler.createProxy(realService);
        dynamicProxy.addUser("李四");
        String user = dynamicProxy.getUser(2);
        System.out.println("返回值: " + user);
    }
}
