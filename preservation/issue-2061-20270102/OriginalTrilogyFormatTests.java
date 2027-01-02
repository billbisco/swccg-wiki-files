package com.gempukku.swccgo.game.formats;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.DeckInvalidException;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgFormat;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original Trilogy Only (OTO): Classic (no v-cards), and the Maintenance cards with it. */
public class OriginalTrilogyFormatTests {
    private static final SwccgFormat OTO = VirtualTableScenario._formatLibrary.getFormat("original_trilogy");
    private static final SwccgFormat CLASSIC = VirtualTableScenario._formatLibrary.getFormat("classic_no_virtual");

    private static boolean allows(SwccgFormat format, String id) {
        try {
            format.validateCard(id, false);
            return true;
        } catch (DeckInvalidException e) {
            return false;
        }
    }

    @Test
    public void ItIsInTheHallWithDecipherSetsOnly() {
        assertEquals("Original Trilogy Only", OTO.getName());
        assertTrue(VirtualTableScenario._formatLibrary.getHallFormats().containsKey("original_trilogy"));
        assertEquals(CLASSIC.getValidSets(), OTO.getValidSets());
        assertTrue(OTO.getBannedCards().isEmpty());
        assertFalse(allows(OTO, "200_1"));
        assertFalse(allows(OTO, "301_1"));
    }

    @Test
    public void EveryCardWithoutTheEpisodeIAndShieldIconsIsAllowed() {
        int maintenance = 0;
        for (int set : OTO.getValidSets())
            for (int number = 1; number <= 330; number++) {
                String id = set + "_" + number;
                SwccgCardBlueprint card = VirtualTableScenario._cardLibrary.getSwccgoCardBlueprint(id);
                if (card == null || card.getCardCategory() == CardCategory.GAME_AID)
                    continue;
                assertEquals(id + " " + card.getTitle(), !card.hasIcon(Icon.EPISODE_I) && !card.hasIcon(Icon.DEFENSIVE_SHIELD), allows(OTO, id));
                // the one difference to Classic (no v-cards)
                assertEquals(id + " " + card.getTitle(), card.hasIcon(Icon.MAINTENANCE), allows(OTO, id) != allows(CLASSIC, id));
                if (card.hasIcon(Icon.MAINTENANCE))
                    maintenance++;
            }
        assertEquals(7, maintenance);
    }

    @Test
    public void CardsOfTheLateSetsBelongWhenTheyAreOfTheOriginalTrilogy() {
        // Chewie, Enraged; Boba Fett, Bounty Hunter (Maintenance); Caldera Righim (Tatooine); Battle Order & First Strike (Coruscant)
        for (String id : List.of("13_9", "13_59", "11_1", "12_129"))
            assertTrue(id, allows(OTO, id));
        // Theed Palace has nothing but Episode I; Battle Order the Defensive Shield
        for (String id : List.of("14_1", "13_54"))
            assertFalse(id, allows(OTO, id));
    }
}
