package com.narxoz.rpg.battle;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class BattleEngine {

    private static BattleEngine instance;

    private static final long DEFAULT_SEED = 1L;
    private Random random = new Random(DEFAULT_SEED);

    private BattleEngine() { }

    public static BattleEngine getInstance() {
        if (instance == null) {
            instance = new BattleEngine();
        }
        return instance;
    }

    public BattleEngine setRandomSeed(long seed) {
        this.random = new Random(seed);
        return this;
    }

    public void reset() {
        this.random = new Random(DEFAULT_SEED);
    }

    public EncounterResult runEncounter(List<Combatant> teamA, List<Combatant> teamB) {
        EncounterResult result = new EncounterResult();

        if (teamA == null || teamB == null) {
            result.setWinner("Invalid");
            result.setRounds(0);
            result.addLog("[ERROR] teamA/teamB is null");
            return result;
        }

        List<Combatant> a = new ArrayList<>(teamA);
        List<Combatant> b = new ArrayList<>(teamB);

        removeDead(a);
        removeDead(b);

        if (a.isEmpty() && b.isEmpty()) {
            result.setWinner("Draw");
            result.setRounds(0);
            result.addLog("Both teams have no living combatants at start.");
            return result;
        }
        if (a.isEmpty()) {
            result.setWinner("Team B");
            result.setRounds(0);
            result.addLog("Team A has no living combatants at start.");
            return result;
        }
        if (b.isEmpty()) {
            result.setWinner("Team A");
            result.setRounds(0);
            result.addLog("Team B has no living combatants at start.");
            return result;
        }

        int rounds = 0;
        result.addLog("Battle started: Team A (" + a.size() + ") vs Team B (" + b.size() + ")");

        while (!a.isEmpty() && !b.isEmpty()) {
            rounds++;
            result.addLog("\n--- Round " + rounds + " ---");

            performAttacks("A", a, "B", b, result);
            if (b.isEmpty()) break;

            performAttacks("B", b, "A", a, result);
        }

        result.setRounds(rounds);
        result.setWinner(a.isEmpty() ? "Team B" : "Team A");
        result.addLog("\nBattle ended. Winner: " + result.getWinner());
        return result;
    }

    private void performAttacks(
            String attackerTeamName,
            List<Combatant> attackers,
            String defenderTeamName,
            List<Combatant> defenders,
            EncounterResult result
    ) {
        for (int i = 0; i < attackers.size(); i++) {
            Combatant attacker = attackers.get(i);
            if (attacker == null || !attacker.isAlive()) continue;
            if (defenders.isEmpty()) return;

            Combatant target = firstLiving(defenders);
            if (target == null) return;

            int damage = Math.max(0, attacker.getAttackPower());

            result.addLog(attackerTeamName + ":" + attacker.getName()
                    + " attacks " + defenderTeamName + ":" + target.getName()
                    + " for " + damage + " damage.");

            target.takeDamage(damage);

            if (!target.isAlive()) {
                result.addLog(defenderTeamName + ":" + target.getName() + " died and is removed.");
                defenders.remove(target);
            }
        }

        removeDead(defenders);
        removeDead(attackers);
    }

    private Combatant firstLiving(List<Combatant> team) {
        for (Combatant c : team) {
            if (c != null && c.isAlive()) return c;
        }
        return null;
    }

    private void removeDead(List<Combatant> team) {
        team.removeIf(c -> c == null || !c.isAlive());
    }
}