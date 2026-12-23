package sol;

public class TrainingGroundTest {
    public static void main(String[] args) {
        assert TrainingGround.inArc(2, 0, false);
        assert !TrainingGround.inArc(2, 1, false);
        assert TrainingGround.inArc(2, 1, true);
        assert !TrainingGround.inArc(1, 2, true);
        for (boolean sweep : new boolean[]{true, false}) {
            assert !TrainingGround.inArc(-1, 0, sweep);
            assert !TrainingGround.inArc(3.01, 0, sweep);
        }
        var a = new TrainingGround.Session();
        var b = new TrainingGround.Session();
        a.stage = 2;
        for (int i = 0; i < 3; i++) {
            assert a.beginDodge(true);
            assert !a.beginDodge(true);
            assert !a.beginDodge(false);
        }
        assert !b.beginDodge(true);
        a.stage = 3;
        for (int ticks : new int[]{24, 24, 7, 45}) {
            a.finishCut();
            assert a.rest == ticks;
            assert b.pattern == 0 && b.rest == 24;
        }
        assert a.pattern == 0;
        assert !a.canDefend() && a.opening == 45;
        a.resetAttack();
        assert a.canDefend() && !b.canDefend();
        a.counter = true;
        assert !a.canDefend();
        a.finishCut();
        assert !a.counter && a.pattern == 0;
        a.defenseCooldown = 52;
        assert !a.canDefend();
        a.resetAttack();
        a.impact = 3;
        assert !a.canDefend();
        System.out.println("Kael tests passed");
    }
}
