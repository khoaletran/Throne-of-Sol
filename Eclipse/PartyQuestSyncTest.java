package sol;

public final class PartyQuestSyncTest {
    public static void main(String[] args) {
        assert PartyQuestSync.samePuzzleStage(13, 13);
        assert PartyQuestSync.samePuzzleStage(80, 80);
        assert !PartyQuestSync.samePuzzleStage(3, 53) : "must not sync across different stages";
        assert !PartyQuestSync.samePuzzleStage(0, 0) : "must not sync before chapter starts";
        assert !PartyQuestSync.samePuzzleStage(1, 1);
        assert PartyQuestSync.mergeBitmask(0b01, 0b10) == 0b11;
        assert PartyQuestSync.mergeBitmask(0b11, 0b01) == 0b11;

        assert PartyQuestSync.shouldSyncPair(true, true, true, false);
        assert !PartyQuestSync.shouldSyncPair(false, true, true, false);
        assert !PartyQuestSync.shouldSyncPair(true, false, true, false);
        assert !PartyQuestSync.shouldSyncPair(true, true, false, false);
        assert !PartyQuestSync.shouldSyncPair(true, true, true, true);

        System.out.println("PartyQuestSyncTest PASS");
    }
}
