import java.rmi.RemoteException;
import java.util.Observable;
import java.util.Observer;
import java.util.StringTokenizer;

// Lab2: Overbook announcement component (Modification B)
public class OverbookMonitor implements Observer {

    // Use DBInterface so this monitor can work with an RMI stub.
    private DBInterface db;

    public OverbookMonitor(DBInterface db) {
        this.db = db;
        // Listen to registration-made event
        EventBus.subscribeTo(EventBus.EV_REGISTRATION_MADE, this);
    }

    @Override
    public void update(Observable event, Object param) {

        // Defensive check: ensure param format is correct.
        if (!(param instanceof String)) {
            return;
        }

        StringTokenizer st = new StringTokenizer((String) param);
        if (st.countTokens() < 2) {
            return;
        }

        String cid = st.nextToken();
        String section = st.nextToken();

        try {
            // Remote call: fetch course record from DB over RMI.
            Course c = db.getCourseRecord(cid, section);
            if (c == null) {
                return;
            }

            int count = c.getRegisteredStudents().size();

            // Overbooking rule: if registered count exceeds capacity (example: 3)
            if (count > 3) {
                // Lab3: printing happens on client side, so we announce a message.
                EventBus.announce(
                    EventBus.EV_SHOW,
                    "Overbooked! " + cid + " " + section + " has " + count + " students registered."
                );
            }

        } catch (RemoteException e) {
            // Client-side friendly error message (Lab3: printing happens on client side).
            EventBus.announce(EventBus.EV_SHOW, "Network error: cannot reach database service");
        }
    }
}