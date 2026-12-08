package logic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Lịch sử nước đi của ván cờ (ngăn xếp các {@link MoveRecord}).
 * Đồng thời đếm số lần lặp lại của mỗi thế cờ để áp dụng luật hòa lặp 3 lần.
 */
public class MoveHistory {

    private final List<MoveRecord> records = new ArrayList<>();
    private String initialPositionKey;

    public void reset(String initialPositionKey) {
        records.clear();
        this.initialPositionKey = initialPositionKey;
    }

    public void push(MoveRecord record) {
        records.add(record);
    }

    public Optional<MoveRecord> pop() {
        if (records.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(records.remove(records.size() - 1));
    }

    public Optional<MoveRecord> last() {
        return records.isEmpty() ? Optional.empty() : Optional.of(records.get(records.size() - 1));
    }

    public boolean isEmpty() {
        return records.isEmpty();
    }

    public int size() {
        return records.size();
    }

    /** Danh sách chỉ đọc. */
    public List<MoveRecord> getRecords() {
        return Collections.unmodifiableList(records);
    }

    /** Số lần thế cờ {@code key} đã xuất hiện (bao gồm thế ban đầu). */
    public int countOccurrences(String key) {
        int count = key.equals(initialPositionKey) ? 1 : 0;
        for (MoveRecord r : records) {
            if (key.equals(r.getPositionKeyAfter())) {
                count++;
            }
        }
        return count;
    }

    /** Biên bản ván cờ dạng "1. e4 e5 2. Nf3 ...". */
    public String toPgnMoveText() {
        StringBuilder sb = new StringBuilder();
        for (MoveRecord r : records) {
            if (r.getColor() == model.PieceColor.WHITE) {
                sb.append(r.getMoveNumber()).append(". ");
            } else if (sb.length() == 0) {
                sb.append(r.getMoveNumber()).append("... ");
            }
            sb.append(r.getSan()).append(' ');
        }
        return sb.toString().trim();
    }
}
