package parter.orders;

/** Догоняет копию базы до основной. Запускается по расписанию несколько раз в секунду. */
public class Replication implements Runnable {

    private final PrimaryOrderStore primary;
    private final ReplicaOrderStore replica;

    public Replication(PrimaryOrderStore primary, ReplicaOrderStore replica) {
        this.primary = primary;
        this.replica = replica;
    }

    @Override
    public void run() {
        replica.catchUp(primary);
    }
}
