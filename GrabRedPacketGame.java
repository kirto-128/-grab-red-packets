import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class GrabRedPacketGame {

    // 红包金额范围
    private static final int MIN_AMOUNT = 0;
    private static final int MAX_AMOUNT = 100;

    // 参与人数
    private static final int PLAYER_COUNT = 100;

    // 线程池
    private static final ExecutorService threadPool = Executors.newFixedThreadPool(20);

    // 用于存储所有玩家的抢红包结果
    private static List<PlayerResult> results = Collections.synchronizedList(new ArrayList<>());

    // 已抢标记，使用原子整数保证线程安全
    private static AtomicInteger grabbedCount = new AtomicInteger(0);

    // 玩家结果类
    static class PlayerResult {
        String playerName;
        int amount;

        public PlayerResult(String playerName, int amount) {
            this.playerName = playerName;
            this.amount = amount;
        }

        @Override
        public String toString() {
            return playerName + " 抢到: " + amount + " 元";
        }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("========== 抢红包游戏开始 ==========");
        System.out.println("参与人数: " + PLAYER_COUNT + " 人");
        System.out.println("红包金额范围: " + MIN_AMOUNT + " - " + MAX_AMOUNT + " 元");
        System.out.println();

        long startTime = System.currentTimeMillis();

        // 创建100个玩家任务
        CountDownLatch latch = new CountDownLatch(PLAYER_COUNT);

        for (int i = 1; i <= PLAYER_COUNT; i++) {
            final String playerName = "玩家" + String.format("%03d", i);
            threadPool.submit(() -> {
                try {
                    grabRedPacket(playerName);
                } finally {
                    latch.countDown();
                }
            });
        }

        // 等待所有玩家完成抢红包
        latch.await();

        // 关闭线程池
        threadPool.shutdown();

        long endTime = System.currentTimeMillis();

        // 按抢到的金额降序排列
        results.sort((a, b) -> b.amount - a.amount);

        System.out.println();
        System.out.println("========== 抢红包结果 (降序排列) ==========");
        for (int i = 0; i < results.size(); i++) {
            System.out.println("第 " + (i + 1) + " 名: " + results.get(i));
        }

        System.out.println();
        System.out.println("游戏完成！耗时: " + (endTime - startTime) + " ms");
        System.out.println("线程池状态: " + (threadPool.isTerminated() ? "已关闭" : "运行中"));
    }

    /**
     * 抢红包逻辑
     * 每个玩家只能抢一次，使用AtomicInteger保证线程安全
     */
    private static void grabRedPacket(String playerName) {
        // 检查该玩家是否已抢过
        int currentCount = grabbedCount.incrementAndGet();

        if (currentCount > PLAYER_COUNT) {
            // 超过总人数，不允许抢
            return;
        }

        // 生成随机红包金额 [0, 100]
        Random random = new Random();
        int amount = random.nextInt(MAX_AMOUNT - MIN_AMOUNT + 1);

        // 模拟抢红包过程
        try {
            Thread.sleep(random.nextInt(10));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // 将结果添加到结果列表
        results.add(new PlayerResult(playerName, amount));

        System.out.println(playerName + " 抢到了 " + amount + " 元红包！");
    }
}
