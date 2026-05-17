package org.example.designpattern;

import java.util.ArrayList;
import java.util.List;

/**
 * 观察者模式 - 定义对象间一对多的依赖关系
 */
public class ObserverPattern {

    // 观察者接口
    interface Observer {
        void update(String message);
    }

    // 被观察者
    static class EventPublisher {
        private final List<Observer> observers = new ArrayList<>();
        private String state;

        public void addObserver(Observer observer) {
            observers.add(observer);
        }

        public void removeObserver(Observer observer) {
            observers.remove(observer);
        }

        public void setState(String state) {
            this.state = state;
            notifyObservers();
        }

        private void notifyObservers() {
            for (Observer observer : observers) {
                observer.update(state);
            }
        }
    }

    // 具体观察者
    static class EmailNotifier implements Observer {
        @Override
        public void update(String message) {
            System.out.println("[邮件通知] " + message);
        }
    }

    static class SMSNotifier implements Observer {
        @Override
        public void update(String message) {
            System.out.println("[短信通知] " + message);
        }
    }

    static class AppPushNotifier implements Observer {
        @Override
        public void update(String message) {
            System.out.println("[APP推送] " + message);
        }
    }

    public static void main(String[] args) {
        EventPublisher publisher = new EventPublisher();

        Observer email = new EmailNotifier();
        Observer sms = new SMSNotifier();
        Observer appPush = new AppPushNotifier();

        publisher.addObserver(email);
        publisher.addObserver(sms);
        publisher.addObserver(appPush);

        System.out.println("===== 发布订单创建事件 =====");
        publisher.setState("订单已创建，订单号: ORD-2024-001");

        System.out.println("\n===== 移除短信通知，发布发货事件 =====");
        publisher.removeObserver(sms);
        publisher.setState("订单已发货，快递单号: SF-123456");
    }
}
