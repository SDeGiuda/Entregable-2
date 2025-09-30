package Game;
import Game.Events.MoveEvent;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class GameEventBus {
    private final BlockingQueue<Object> queue;

    public GameEventBus() {
        queue = new LinkedBlockingQueue<>();
    }

    public void publish(Object event) {
        queue.offer(event);
    }

    public Object take() throws InterruptedException {
        return queue.take();
    }
}