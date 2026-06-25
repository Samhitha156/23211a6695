import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

class Notification {
    String id;
    String type;
    String message;
    String timestamp;

    Notification(String id, String type,
                 String message, String timestamp) {
        this.id = id;
        this.type = type;
        this.message = message;
        this.timestamp = timestamp;
    }
}

public class PriorityNotification {

    static int getWeight(String type) {
        if(type.equals("Placement")) return 3;
        if(type.equals("Result")) return 2;
        return 1;
    }

    static long getPriority(Notification n) {

        LocalDateTime time =
            LocalDateTime.parse(
                n.timestamp,
                DateTimeFormatter.ofPattern(
                    "yyyy-MM-dd HH:mm:ss"
                )
            );

        long epoch =
            time.atZone(
                java.time.ZoneId.systemDefault()
            ).toEpochSecond();

        return getWeight(n.type) * 1000000000L + epoch;
    }

    public static void main(String[] args) {

        List<Notification> list =
            new ArrayList<>();

        list.add(
            new Notification(
                "1",
                "Result",
                "Mid Sem Result",
                "2026-04-22 17:51:30"
            )
        );

        list.add(
            new Notification(
                "2",
                "Placement",
                "CSX Corporation Hiring",
                "2026-04-22 17:51:18"
            )
        );

        list.add(
            new Notification(
                "3",
                "Event",
                "Farewell",
                "2026-04-22 17:51:06"
            )
        );

        list.add(
            new Notification(
                "4",
                "Placement",
                "Google Hiring",
                "2026-04-22 18:10:00"
            )
        );

        list.sort(
            (a,b) ->
            Long.compare(
                getPriority(b),
                getPriority(a)
            )
        );

        System.out.println(
            "TOP PRIORITY NOTIFICATIONS"
        );

        for(Notification n : list) {

            System.out.println(
                n.type + " | " +
                n.message + " | " +
                n.timestamp
            );
        }
    }
}

# Stage 6

## Priority Calculation

Priority is calculated using:

- Placement = 3
- Result = 2
- Event = 1

Notifications with higher weight have higher priority.

For notifications of the same type, more recent notifications receive higher priority.

## Efficient Maintenance of Top 10

Use a Min Heap (Priority Queue) of size 10.

Algorithm:

1. Insert new notification.
2. If heap size becomes greater than 10, remove the lowest priority notification.
3. Heap always contains the Top 10 notifications.

Time Complexity:

O(log 10) ≈ O(1)