package harness;

import com.prehistoricreborn.entity.pet.PetTrust;
import com.prehistoricreborn.entity.pet.PetTrust.NestResponse;
import com.prehistoricreborn.entity.pet.PetTrust.Relation;

/**
 * The small pets' "is this a threat to me?" decision (PetTrust): a tamed pet never warns, hisses at, startles at or runs
 * from its owner or the owner's side (mount, pets, team, what the owner throws), and greets its owner at its nest; other
 * players only get a tamed pet's warning; a wild one warns everyone and pecks a player who keeps coming only when
 * [aggression] carnivoresAttackPlayers is on; creatures that keep coming are pecked.
 */
public final class PetTrustTest {
    private static int fails;

    private static void check(String what, boolean ok, String detail) {
        System.out.println((ok ? "  ok   " : "  FAIL ") + what + (ok ? "" : " - " + detail));
        if (!ok) fails++;
    }

    private static void nest(String what, NestResponse expected, boolean tame, Relation r, boolean exempt, boolean attackPlayers,
                             boolean canAttack, double dist) {
        NestResponse got = PetTrust.atNest(tame, r, exempt, attackPlayers, canAttack, dist);
        check(what, got == expected, "expected " + expected + ", got " + got);
    }

    public static void main(String[] args) {
        // ---- threat at all
        check("tamed: its owner is no threat", !PetTrust.isThreat(true, Relation.OWNER), "threat");
        check("tamed: the owner's side (mount, pets, team, the owner's egg) is no threat", !PetTrust.isThreat(true, Relation.OWNERS_SIDE), "threat");
        check("tamed: a stranger may be", PetTrust.isThreat(true, Relation.STRANGER), "not a threat");
        check("tamed: a creature may be", PetTrust.isThreat(true, Relation.CREATURE), "not a threat");
        check("wild: any player may be", PetTrust.isThreat(false, Relation.STRANGER), "not a threat");
        check("nothing is no threat", !PetTrust.isThreat(false, Relation.NONE) && !PetTrust.isThreat(true, Relation.NONE), "threat");
        check("only a tamed pet trusts anyone", !PetTrust.trusted(false, Relation.OWNER) && !PetTrust.trusted(false, Relation.OWNERS_SIDE),
                "a wild one trusts");

        // ---- sounds: the startle, the hiss, going over to look
        for (boolean near : new boolean[]{false, true}) {
            check("tamed: no startle at its owner's noise (near=" + near + ")", !PetTrust.startledBySound(true, false, Relation.OWNER, near), "startled");
            check("tamed: no startle at the owner's side (near=" + near + ")", !PetTrust.startledBySound(true, false, Relation.OWNERS_SIDE, near), "startled");
        }
        check("tamed: no startle at a maker-less noise beside its owner", !PetTrust.startledBySound(true, false, Relation.NONE, true), "startled");
        check("tamed: startled by a maker-less noise far from its owner", PetTrust.startledBySound(true, false, Relation.NONE, false), "calm");
        check("tamed: startled by a stranger's noise", PetTrust.startledBySound(true, false, Relation.STRANGER, true), "calm");
        check("tamed: startled by a creature's noise", PetTrust.startledBySound(true, false, Relation.CREATURE, false), "calm");
        check("tamed, sitting: never startled", !PetTrust.startledBySound(true, true, Relation.STRANGER, false)
                && !PetTrust.startledBySound(true, true, Relation.CREATURE, false), "startled");
        check("wild: startled by a player", PetTrust.startledBySound(false, false, Relation.STRANGER, false), "calm");
        check("wild: startled by a maker-less noise", PetTrust.startledBySound(false, false, Relation.NONE, true), "calm");

        // ---- at the nest
        for (boolean cfg : new boolean[]{false, true}) {
            for (double d : new double[]{0.5D, 2.0D, 3.0D, 5.5D}) {
                String at = " (" + d + " blocks, carnivoresAttackPlayers=" + cfg + ")";
                nest("tamed: never the display at its owner" + at, d < PetTrust.NEST_GREET_DISTANCE ? NestResponse.GREET : NestResponse.IGNORE,
                        true, Relation.OWNER, false, cfg, true, d);
                nest("tamed: never the display at the owner's side" + at, NestResponse.IGNORE, true, Relation.OWNERS_SIDE, false, cfg, true, d);
                nest("tamed: a stranger is only warned" + at, NestResponse.WARN, true, Relation.STRANGER, false, cfg, true, d);
                nest("wild: a player is warned, pecked only if they keep coming and the config allows" + at,
                        cfg && d < PetTrust.NEST_PECK_DISTANCE ? NestResponse.PECK : NestResponse.WARN, false, Relation.STRANGER, false, cfg, true, d);
                nest("tamed: a creature that keeps coming is pecked" + at, d < PetTrust.NEST_PECK_DISTANCE ? NestResponse.PECK : NestResponse.WARN,
                        true, Relation.CREATURE, false, cfg, true, d);
            }
        }
        nest("wild: no peck where it can't attack (Peaceful)", NestResponse.WARN, false, Relation.STRANGER, false, true, false, 1.0D);
        nest("a player in creative / spectator is ignored", NestResponse.IGNORE, false, Relation.STRANGER, true, true, true, 1.0D);
        nest("nobody: nothing", NestResponse.IGNORE, true, Relation.NONE, false, true, true, 1.0D);
        nest("a wild one has no owner to greet", NestResponse.WARN, false, Relation.CREATURE, false, true, true, 3.0D);

        if (fails > 0) {
            System.out.println("PetTrustTest: " + fails + " FAILED");
            System.exit(1);
        }
        System.out.println("PetTrustTest: all passed");
    }
}
