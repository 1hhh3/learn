package org.example.designpattern;

/**
 * 策略模式 - 定义算法族，让它们可以互相替换
 */
public class StrategyPattern {

    // 策略接口
    interface PayStrategy {
        void pay(double amount);
    }

    // 具体策略
    static class AliPay implements PayStrategy {
        @Override
        public void pay(double amount) {
            System.out.println("支付宝支付: ¥" + amount);
        }
    }

    static class WeChatPay implements PayStrategy {
        @Override
        public void pay(double amount) {
            System.out.println("微信支付: ¥" + amount);
        }
    }

    static class CreditCardPay implements PayStrategy {
        @Override
        public void pay(double amount) {
            System.out.println("信用卡支付: ¥" + amount);
        }
    }

    // 上下文
    static class PaymentContext {
        private PayStrategy strategy;

        public void setStrategy(PayStrategy strategy) {
            this.strategy = strategy;
        }

        public void executePayment(double amount) {
            if (strategy == null) throw new IllegalStateException("未设置支付策略");
            strategy.pay(amount);
        }
    }

    public static void main(String[] args) {
        PaymentContext context = new PaymentContext();

        context.setStrategy(new AliPay());
        context.executePayment(99.9);

        context.setStrategy(new WeChatPay());
        context.executePayment(199.0);

        context.setStrategy(new CreditCardPay());
        context.executePayment(599.0);

        // Lambda 方式
        System.out.println("\n===== Lambda策略 =====");
        context.setStrategy(amount -> System.out.println("数字人民币支付: ¥" + amount));
        context.executePayment(88.8);
    }
}
