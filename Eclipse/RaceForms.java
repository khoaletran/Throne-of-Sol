package sol;

import java.util.Map;
import java.util.UUID;

final class RaceForms {
    static int[] visible(int[] form) {
        return form != null && form.length == 2 && form[0] >= 1 && form[0] <= 9
                && form[1] >= 1 && form[1] <= 3 ? form : null;
    }

    static void receive(Map<UUID,int[]> forms, String data) {
        String[] fields = data.split("[|]", -1);
        if (fields.length < 2) return;
        UUID id;
        try { id = UUID.fromString(fields[1]); }
        catch (IllegalArgumentException invalid) { return; }
        // Race 0 is a normal join state before the player chooses a race.
        forms.remove(id);
        if (fields.length != 4) return;
        try {
            int[] form = visible(new int[]{Integer.parseInt(fields[2]), Integer.parseInt(fields[3])});
            if (form != null) forms.put(id, form);
        } catch (NumberFormatException invalid) {
            // Wait for the next sync, leaving only the base skin visible.
        }
    }
}
