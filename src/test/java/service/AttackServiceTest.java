package service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.easymock.EasyMock;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import model.BattleResult;
import model.Continent;
import model.GamePhase;
import model.GameState;
import model.Player;
import model.Territory;

public class AttackServiceTest {

    @Test
    void T1_shouldAllowAttackIfTerritoriesAdjacentAndOwnedByDifferentPlayers() {
        TerritoryAdjacencyService adjacencyService
                = new TerritoryAdjacencyService();
        Random rand = new Random();
        DiceService diceService = new DiceService(rand);
        AttackService attackService = new AttackService(
                adjacencyService,
                diceService
        );
        List<Territory> controlledTerritories1 = new ArrayList<>();
        List<Territory> controlledTerritories2 = new ArrayList<>();
        Player attacker = new Player(
                1,
                "A",
                PlayerColor.RED,
                1,
                controlledTerritories1
        );
        Player defender = new Player(
                2,
                "B",
                PlayerColor.BLUE,
                1,
                controlledTerritories2
        );
        Territory atackingTerritory = new Territory(
                "Western United States",
                attacker,
                5,
                Continent.NORTH_AMERICA
        );
        Territory defendingTerritory = new Territory(
                "Eastern United States",
                defender,
                1,
                Continent.NORTH_AMERICA
        );
        controlledTerritories1.add(atackingTerritory);
        controlledTerritories2.add(defendingTerritory);
        attacker.setControlledTerritories(controlledTerritories1);
        defender.setControlledTerritories(controlledTerritories2);
        assertTrue(attackService.canAttack(
                attacker,
                atackingTerritory,
                defendingTerritory
        )
        );
    }

    @Test
    void T16_shouldAllowAttackWhenAttackingTerritoryHasExactlyTwoArmies() {
        TerritoryAdjacencyService adjacencyService
                = new TerritoryAdjacencyService();
        Random rand = new Random();
        DiceService diceService = new DiceService(rand);
        AttackService attackService = new AttackService(
                adjacencyService,
                diceService
        );
        List<Territory> controlledTerritories1 = new ArrayList<>();
        List<Territory> controlledTerritories2 = new ArrayList<>();
        Player attacker = new Player(
                1,
                "A",
                PlayerColor.RED,
                1,
                controlledTerritories1
        );
        Player defender = new Player(
                2,
                "B",
                PlayerColor.BLUE,
                1,
                controlledTerritories2
        );
        Territory atackingTerritory = new Territory(
                "Western United States",
                attacker,
                2,
                Continent.NORTH_AMERICA
        );
        Territory defendingTerritory = new Territory(
                "Eastern United States",
                defender,
                1,
                Continent.NORTH_AMERICA
        );
        controlledTerritories1.add(atackingTerritory);
        controlledTerritories2.add(defendingTerritory);
        attacker.setControlledTerritories(controlledTerritories1);
        defender.setControlledTerritories(controlledTerritories2);
        assertTrue(attackService.canAttack(
                attacker,
                atackingTerritory,
                defendingTerritory
        ));
    }

    @Test
    void T2_shouldRejectAttackIfAttackingTerritoryIsNotOwnedByCurrentPlayer() {
        TerritoryAdjacencyService adjacencyService
                = new TerritoryAdjacencyService();
        Random rand = new Random();
        DiceService diceService = new DiceService(rand);
        AttackService attackService = new AttackService(
                adjacencyService,
                diceService
        );
        List<Territory> controlledTerritories1 = new ArrayList<>();
        List<Territory> controlledTerritories2 = new ArrayList<>();
        List<Territory> controlledTerritories3 = new ArrayList<>();
        Player attacker = new Player(
                1,
                "A",
                PlayerColor.RED,
                1,
                controlledTerritories1
        );
        Player defender = new Player(
                2,
                "B",
                PlayerColor.BLUE,
                1,
                controlledTerritories2
        );
        Player otherPlayer = new Player(
                3,
                "C",
                PlayerColor.GREEN,
                1,
                controlledTerritories3
        );
        Territory atackingTerritory = new Territory(
                "Western United States",
                otherPlayer,
                5,
                Continent.NORTH_AMERICA
        );
        Territory defendingTerritory = new Territory(
                "Eastern United States",
                defender,
                1,
                Continent.NORTH_AMERICA
        );
        controlledTerritories2.add(defendingTerritory);
        controlledTerritories3.add(atackingTerritory);
        attacker.setControlledTerritories(controlledTerritories1);
        defender.setControlledTerritories(controlledTerritories2);
        otherPlayer.setControlledTerritories(controlledTerritories3);
        assertFalse(attackService.canAttack(
                attacker,
                atackingTerritory,
                defendingTerritory
        )
        );
    }

    @Test
    void T3_shouldRejectAttackWhenDefendingTerritoryIsOwnedByCurrentPlayer() {
        TerritoryAdjacencyService adjacencyService
                = new TerritoryAdjacencyService();
        Random rand = new Random();
        DiceService diceService = new DiceService(rand);
        AttackService attackService = new AttackService(
                adjacencyService,
                diceService
        );
        List<Territory> controlledTerritories1 = new ArrayList<>();
        Player attacker = new Player(
                1,
                "A",
                PlayerColor.RED,
                1,
                controlledTerritories1
        );
        Territory atackingTerritory = new Territory(
                "Western United States",
                attacker,
                5,
                Continent.NORTH_AMERICA
        );
        Territory defendingTerritory = new Territory(
                "Eastern United States",
                attacker,
                1,
                Continent.NORTH_AMERICA
        );
        controlledTerritories1.add(atackingTerritory);
        controlledTerritories1.add(defendingTerritory);
        attacker.setControlledTerritories(controlledTerritories1);
        assertFalse(attackService.canAttack(
                attacker,
                atackingTerritory,
                defendingTerritory
        )
        );
    }

    @Test
    void T4_shouldRejectAttackWhenTerritoriesAreNotAdjacent() {
        TerritoryAdjacencyService adjacencyService
                = new TerritoryAdjacencyService();
        Random rand = new Random();
        DiceService diceService = new DiceService(rand);
        AttackService attackService = new AttackService(
                adjacencyService,
                diceService
        );
        List<Territory> controlledTerritories1 = new ArrayList<>();
        List<Territory> controlledTerritories2 = new ArrayList<>();
        Player attacker = new Player(
                1,
                "A",
                PlayerColor.RED,
                1,
                controlledTerritories1
        );
        Player defender = new Player(
                2,
                "B",
                PlayerColor.BLUE,
                1,
                controlledTerritories2
        );
        Territory atackingTerritory = new Territory(
                "Alberta",
                attacker,
                5,
                Continent.NORTH_AMERICA
        );
        Territory defendingTerritory = new Territory(
                "Eastern United States",
                defender,
                1,
                Continent.NORTH_AMERICA
        );
        controlledTerritories1.add(atackingTerritory);
        controlledTerritories2.add(defendingTerritory);
        attacker.setControlledTerritories(controlledTerritories1);
        defender.setControlledTerritories(controlledTerritories2);
        assertFalse(attackService.canAttack(
                attacker,
                atackingTerritory,
                defendingTerritory
        )
        );
    }

    @Test
    void T5_shouldRejectAttackWhenAttackingTerritoryHasOnlyOneArmy() {
        TerritoryAdjacencyService adjacencyService
                = new TerritoryAdjacencyService();
        Random rand = new Random();
        DiceService diceService = new DiceService(rand);
        AttackService attackService = new AttackService(
                adjacencyService,
                diceService
        );
        List<Territory> controlledTerritories1 = new ArrayList<>();
        List<Territory> controlledTerritories2 = new ArrayList<>();
        Player attacker = new Player(
                1,
                "A",
                PlayerColor.RED,
                1,
                controlledTerritories1
        );
        Player defender = new Player(
                2,
                "B",
                PlayerColor.BLUE,
                1,
                controlledTerritories2
        );
        Territory atackingTerritory = new Territory(
                "Western United States",
                attacker,
                1,
                Continent.NORTH_AMERICA
        );
        Territory defendingTerritory = new Territory(
                "Eastern United States",
                defender,
                1,
                Continent.NORTH_AMERICA
        );
        controlledTerritories1.add(atackingTerritory);
        controlledTerritories2.add(defendingTerritory);
        attacker.setControlledTerritories(controlledTerritories1);
        defender.setControlledTerritories(controlledTerritories2);
        assertFalse(attackService.canAttack(
                attacker,
                atackingTerritory,
                defendingTerritory
        )
        );
    }

    @Test
    void T6_shouldAllowAttackerToRollUpToThreeDiceWhenEnoughArmiesExist() {
        TerritoryAdjacencyService adjacencyService
                = new TerritoryAdjacencyService();
        Random rand = EasyMock.createMock(Random.class);
        // Executes such that all attacker rolls occur first 
        // followed by all defender rolls
        EasyMock.expect(rand.nextInt(6)).andReturn(0);
        EasyMock.expect(rand.nextInt(6)).andReturn(2);
        EasyMock.expect(rand.nextInt(6)).andReturn(2);
        EasyMock.expect(rand.nextInt(6)).andReturn(5);
        EasyMock.replay(rand);
        DiceService diceService = new DiceService(rand);
        AttackService attackService = new AttackService(
                adjacencyService,
                diceService
        );
        List<Territory> controlledTerritories1 = new ArrayList<>();
        List<Territory> controlledTerritories2 = new ArrayList<>();
        Player attacker = new Player(
                1,
                "A",
                PlayerColor.RED,
                1,
                controlledTerritories1
        );
        Player defender = new Player(
                2,
                "B",
                PlayerColor.BLUE,
                1,
                controlledTerritories2
        );
        Territory atackingTerritory = new Territory(
                "Western United States",
                attacker,
                4,
                Continent.NORTH_AMERICA
        );
        Territory defendingTerritory = new Territory(
                "Eastern United States",
                defender,
                1,
                Continent.NORTH_AMERICA
        );
        controlledTerritories1.add(atackingTerritory);
        controlledTerritories2.add(defendingTerritory);
        attacker.setControlledTerritories(controlledTerritories1);
        defender.setControlledTerritories(controlledTerritories2);
        BattleResult result = attackService.resolveBattleRound(
                attacker,
                atackingTerritory,
                defendingTerritory,
                3,
                1
        );
        assertEquals(1, result.getAttackerLosses());
        assertEquals(0, result.getDefenderLosses());
        assertEquals(List.of(3, 3, 1), result.getAttackerRolls());
        assertEquals(List.of(6), result.getDefenderRolls());
    }

    @Test
    void T7_shouldLimitAttackerDiceBasedOnAvailableArmies() {
        TerritoryAdjacencyService adjacencyService
                = new TerritoryAdjacencyService();
        Random rand = EasyMock.createMock(Random.class);
        // Executes such that all attacker rolls occur first 
        // followed by all defender rolls
        EasyMock.expect(rand.nextInt(6)).andReturn(0);
        EasyMock.expect(rand.nextInt(6)).andReturn(2);
        EasyMock.expect(rand.nextInt(6)).andReturn(5);
        EasyMock.replay(rand);
        DiceService diceService = new DiceService(rand);
        AttackService attackService = new AttackService(
                adjacencyService,
                diceService
        );
        List<Territory> controlledTerritories1 = new ArrayList<>();
        List<Territory> controlledTerritories2 = new ArrayList<>();
        Player attacker = new Player(
                1,
                "A",
                PlayerColor.RED,
                1,
                controlledTerritories1
        );
        Player defender = new Player(
                2,
                "B",
                PlayerColor.BLUE,
                1,
                controlledTerritories2
        );
        Territory atackingTerritory = new Territory(
                "Western United States",
                attacker,
                2,
                Continent.NORTH_AMERICA
        );
        Territory defendingTerritory = new Territory(
                "Eastern United States",
                defender,
                1,
                Continent.NORTH_AMERICA
        );
        controlledTerritories1.add(atackingTerritory);
        controlledTerritories2.add(defendingTerritory);
        attacker.setControlledTerritories(controlledTerritories1);
        defender.setControlledTerritories(controlledTerritories2);
        assertThrows(IllegalArgumentException.class,
                () -> attackService.resolveBattleRound(
                        attacker,
                        atackingTerritory,
                        defendingTerritory,
                        2,
                        1
                )
        );
    }

    @Test
    void T8_shouldLimitDefenderDiceToTwoOrOneBasedOnArmyCount() {
        TerritoryAdjacencyService adjacencyService
                = new TerritoryAdjacencyService();
        Random rand = EasyMock.createMock(Random.class);
        // Executes such that all attacker rolls occur first 
        // followed by all defender rolls
        EasyMock.expect(rand.nextInt(6)).andReturn(0);
        EasyMock.expect(rand.nextInt(6)).andReturn(2);
        EasyMock.expect(rand.nextInt(6)).andReturn(5);
        EasyMock.expect(rand.nextInt(6)).andReturn(5);
        EasyMock.expect(rand.nextInt(6)).andReturn(5);
        EasyMock.expect(rand.nextInt(6)).andReturn(5);
        EasyMock.replay(rand);
        DiceService diceService = new DiceService(rand);
        AttackService attackService = new AttackService(
                adjacencyService,
                diceService
        );
        List<Territory> controlledTerritories1 = new ArrayList<>();
        List<Territory> controlledTerritories2 = new ArrayList<>();
        Player attacker = new Player(
                1,
                "A",
                PlayerColor.RED,
                1,
                controlledTerritories1
        );
        Player defender = new Player(
                2,
                "B",
                PlayerColor.BLUE,
                1,
                controlledTerritories2
        );
        Territory atackingTerritory = new Territory(
                "Western United States",
                attacker,
                5,
                Continent.NORTH_AMERICA
        );
        Territory defendingTerritory = new Territory(
                "Eastern United States",
                defender,
                4,
                Continent.NORTH_AMERICA
        );
        controlledTerritories1.add(atackingTerritory);
        controlledTerritories2.add(defendingTerritory);
        attacker.setControlledTerritories(controlledTerritories1);
        defender.setControlledTerritories(controlledTerritories2);
        assertThrows(IllegalArgumentException.class,
                () -> attackService.resolveBattleRound(
                        attacker,
                        atackingTerritory,
                        defendingTerritory,
                        2,
                        3
                )
        );
    }

    @Test
    void T9_shouldCompareHighestDiceFirst() {
        TerritoryAdjacencyService adjacencyService
                = new TerritoryAdjacencyService();
        Random rand = EasyMock.createMock(Random.class);
        // Executes such that all attacker rolls occur first 
        // followed by all defender rolls
        EasyMock.expect(rand.nextInt(6)).andReturn(0);
        EasyMock.expect(rand.nextInt(6)).andReturn(2);
        EasyMock.expect(rand.nextInt(6)).andReturn(5);
        EasyMock.expect(rand.nextInt(6)).andReturn(3);
        EasyMock.expect(rand.nextInt(6)).andReturn(4);
        EasyMock.replay(rand);
        DiceService diceService = new DiceService(rand);
        AttackService attackService = new AttackService(
                adjacencyService,
                diceService
        );
        List<Territory> controlledTerritories1 = new ArrayList<>();
        List<Territory> controlledTerritories2 = new ArrayList<>();
        Player attacker = new Player(
                1,
                "A",
                PlayerColor.RED,
                1,
                controlledTerritories1
        );
        Player defender = new Player(
                2,
                "B",
                PlayerColor.BLUE,
                1,
                controlledTerritories2
        );
        Territory atackingTerritory = new Territory(
                "Western United States",
                attacker,
                4,
                Continent.NORTH_AMERICA
        );
        Territory defendingTerritory = new Territory(
                "Eastern United States",
                defender,
                2,
                Continent.NORTH_AMERICA
        );
        controlledTerritories1.add(atackingTerritory);
        controlledTerritories2.add(defendingTerritory);
        attacker.setControlledTerritories(controlledTerritories1);
        defender.setControlledTerritories(controlledTerritories2);
        BattleResult result = attackService.resolveBattleRound(
                attacker,
                atackingTerritory,
                defendingTerritory,
                3,
                2
        );
        assertEquals(1, result.getAttackerLosses());
        assertEquals(1, result.getDefenderLosses());
    }

    @Test
    void T10_shouldCompareHighestDiceFirstOnlyOneDefend() {
        TerritoryAdjacencyService adjacencyService
                = new TerritoryAdjacencyService();
        Random rand = EasyMock.createMock(Random.class);
        // Executes such that all attacker rolls occur first 
        // followed by all defender rolls
        EasyMock.expect(rand.nextInt(6)).andReturn(0);
        EasyMock.expect(rand.nextInt(6)).andReturn(2);
        EasyMock.expect(rand.nextInt(6)).andReturn(5);
        EasyMock.expect(rand.nextInt(6)).andReturn(3);
        EasyMock.replay(rand);
        DiceService diceService = new DiceService(rand);
        AttackService attackService = new AttackService(
                adjacencyService,
                diceService
        );
        List<Territory> controlledTerritories1 = new ArrayList<>();
        List<Territory> controlledTerritories2 = new ArrayList<>();
        Player attacker = new Player(
                1,
                "A",
                PlayerColor.RED,
                1,
                controlledTerritories1
        );
        Player defender = new Player(
                2,
                "B",
                PlayerColor.BLUE,
                1,
                controlledTerritories2
        );
        Territory atackingTerritory = new Territory(
                "Western United States",
                attacker,
                4,
                Continent.NORTH_AMERICA
        );
        Territory defendingTerritory = new Territory(
                "Eastern United States",
                defender,
                1,
                Continent.NORTH_AMERICA
        );
        controlledTerritories1.add(atackingTerritory);
        controlledTerritories2.add(defendingTerritory);
        attacker.setControlledTerritories(controlledTerritories1);
        defender.setControlledTerritories(controlledTerritories2);
        BattleResult result = attackService.resolveBattleRound(
                attacker,
                atackingTerritory,
                defendingTerritory,
                3,
                1
        );
        assertEquals(0, result.getAttackerLosses());
        assertEquals(1, result.getDefenderLosses());
    }

    @Test
    void T11_shouldApplyDefenderWinsTieRule() {
        TerritoryAdjacencyService adjacencyService
                = new TerritoryAdjacencyService();
        Random rand = EasyMock.createMock(Random.class);
        // Executes such that all attacker rolls occur first
        // followed by all defender rolls
        EasyMock.expect(rand.nextInt(6)).andReturn(2);
        EasyMock.expect(rand.nextInt(6)).andReturn(2);
        EasyMock.expect(rand.nextInt(6)).andReturn(2);
        EasyMock.expect(rand.nextInt(6)).andReturn(2);
        EasyMock.replay(rand);
        DiceService diceService = new DiceService(rand);
        AttackService attackService = new AttackService(
                adjacencyService,
                diceService
        );
        List<Territory> controlledTerritories1 = new ArrayList<>();
        List<Territory> controlledTerritories2 = new ArrayList<>();
        Player attacker = new Player(
                1,
                "A",
                PlayerColor.RED,
                1,
                controlledTerritories1
        );
        Player defender = new Player(
                2,
                "B",
                PlayerColor.BLUE,
                1,
                controlledTerritories2
        );
        Territory atackingTerritory = new Territory(
                "Western United States",
                attacker,
                4,
                Continent.NORTH_AMERICA
        );
        Territory defendingTerritory = new Territory(
                "Eastern United States",
                defender,
                2,
                Continent.NORTH_AMERICA
        );
        controlledTerritories1.add(atackingTerritory);
        controlledTerritories2.add(defendingTerritory);
        attacker.setControlledTerritories(controlledTerritories1);
        defender.setControlledTerritories(controlledTerritories2);
        BattleResult result = attackService.resolveBattleRound(
                attacker,
                atackingTerritory,
                defendingTerritory,
                2,
                2
        );
        assertEquals(2, result.getAttackerLosses());
        assertEquals(0, result.getDefenderLosses());
    }

    @Test
    void T12_defenderTrysToRollMoreDiceThanArmies() {
        TerritoryAdjacencyService adjacencyService
                = new TerritoryAdjacencyService();
        Random rand = EasyMock.createMock(Random.class);
        // Executes such that all attacker rolls occur first
        // followed by all defender rolls
        EasyMock.expect(rand.nextInt(6)).andReturn(2);
        EasyMock.expect(rand.nextInt(6)).andReturn(2);
        EasyMock.expect(rand.nextInt(6)).andReturn(2);
        EasyMock.expect(rand.nextInt(6)).andReturn(2);
        EasyMock.replay(rand);
        DiceService diceService = new DiceService(rand);
        AttackService attackService = new AttackService(
                adjacencyService,
                diceService
        );
        List<Territory> controlledTerritories1 = new ArrayList<>();
        List<Territory> controlledTerritories2 = new ArrayList<>();
        Player attacker = new Player(
                1,
                "A",
                PlayerColor.RED,
                1,
                controlledTerritories1
        );
        Player defender = new Player(
                2,
                "B",
                PlayerColor.BLUE,
                1,
                controlledTerritories2
        );
        Territory atackingTerritory = new Territory(
                "Western United States",
                attacker,
                4,
                Continent.NORTH_AMERICA);
        Territory defendingTerritory = new Territory(
                "Eastern United States",
                defender,
                1,
                Continent.NORTH_AMERICA
        );
        controlledTerritories1.add(atackingTerritory);
        controlledTerritories2.add(defendingTerritory);
        attacker.setControlledTerritories(controlledTerritories1);
        defender.setControlledTerritories(controlledTerritories2);
        assertThrows(IllegalArgumentException.class,
                () -> attackService.resolveBattleRound(
                        attacker,
                        atackingTerritory,
                        defendingTerritory,
                        2,
                        2
                )
        );
    }

    @Test
    void T13_shouldRejectResolveBattleRoundWhenCanAttackIsFalse() {
        TerritoryAdjacencyService adjacencyService
                = new TerritoryAdjacencyService();
        Random rand = EasyMock.createMock(Random.class);
        DiceService diceService = new DiceService(rand);
        AttackService attackService = new AttackService(
                adjacencyService,
                diceService
        );
        List<Territory> controlledTerritories1 = new ArrayList<>();
        List<Territory> controlledTerritories2 = new ArrayList<>();
        List<Territory> controlledTerritories3 = new ArrayList<>();
        Player attacker = new Player(
                1,
                "A",
                PlayerColor.RED,
                1,
                controlledTerritories1
        );
        Player defender = new Player(
                2,
                "B",
                PlayerColor.BLUE,
                1,
                controlledTerritories2
        );
        Player otherPlayer = new Player(
                3,
                "C",
                PlayerColor.GREEN,
                1,
                controlledTerritories3
        );
        Territory atackingTerritory = new Territory(
                "Western United States",
                otherPlayer,
                5,
                Continent.NORTH_AMERICA
        );
        Territory defendingTerritory = new Territory(
                "Eastern United States",
                defender,
                1,
                Continent.NORTH_AMERICA
        );
        controlledTerritories2.add(defendingTerritory);
        controlledTerritories3.add(atackingTerritory);
        attacker.setControlledTerritories(controlledTerritories1);
        defender.setControlledTerritories(controlledTerritories2);
        otherPlayer.setControlledTerritories(controlledTerritories3);
        assertThrows(IllegalArgumentException.class,
                () -> attackService.resolveBattleRound(
                        attacker,
                        atackingTerritory,
                        defendingTerritory,
                        1,
                        1
                )
        );
    }

    @Test
    void T14_shouldRejectAttackerDiceAboveMaximumAllowed() {
        TerritoryAdjacencyService adjacencyService
                = new TerritoryAdjacencyService();
        Random rand = EasyMock.createMock(Random.class);
        DiceService diceService = new DiceService(rand);
        AttackService attackService = new AttackService(
                adjacencyService,
                diceService
        );
        List<Territory> controlledTerritories1 = new ArrayList<>();
        List<Territory> controlledTerritories2 = new ArrayList<>();
        Player attacker = new Player(
                1,
                "A",
                PlayerColor.RED,
                1,
                controlledTerritories1
        );
        Player defender = new Player(
                2,
                "B",
                PlayerColor.BLUE,
                1,
                controlledTerritories2
        );
        Territory atackingTerritory = new Territory(
                "Western United States",
                attacker,
                5,
                Continent.NORTH_AMERICA
        );
        Territory defendingTerritory = new Territory(
                "Eastern United States",
                defender,
                1,
                Continent.NORTH_AMERICA
        );
        controlledTerritories1.add(atackingTerritory);
        controlledTerritories2.add(defendingTerritory);
        attacker.setControlledTerritories(controlledTerritories1);
        defender.setControlledTerritories(controlledTerritories2);
        assertThrows(IllegalArgumentException.class,
                () -> attackService.resolveBattleRound(
                        attacker,
                        atackingTerritory,
                        defendingTerritory,
                        4,
                        1
                )
        );
    }


    @Test
    void findAttackableTargets_returnsOnlyReachableEnemyTerritories() {
        AttackScenario scenario = createAttackScenario(
                GamePhase.ATTACK,
                4,
                2,
                new int[]{}
        );
        Territory weakSource = new Territory(
                "Brazil",
                scenario.attacker,
                1,
                Continent.SOUTH_AMERICA
        );
        Territory weakSourceTarget = new Territory(
                "Argentina",
                scenario.defender,
                2,
                Continent.SOUTH_AMERICA
        );
        Territory unreachableTarget = new Territory(
                "Iceland",
                scenario.defender,
                2,
                Continent.EUROPE
        );
        scenario.attacker.addControlledTerritory(weakSource);
        scenario.defender.addControlledTerritory(weakSourceTarget);
        scenario.defender.addControlledTerritory(unreachableTarget);
        scenario.gameState.setTerritories(List.of(
                scenario.attackingTerritory,
                scenario.defendingTerritory,
                weakSource,
                weakSourceTarget,
                unreachableTarget
        ));

        List<Territory> targets =
                scenario.attackService.findAttackableTargets(
                        scenario.gameState);

        assertEquals(List.of(scenario.defendingTerritory), targets);
        EasyMock.verify(scenario.random);
    }

    @Test
    void findAttackableTargets_skipsUnownedTerritories() {
        AttackScenario scenario = createAttackScenario(
                GamePhase.ATTACK,
                4,
                2,
                new int[]{}
        );
        Territory unownedTerritory = new Territory(
                "Ontario",
                null,
                2,
                Continent.NORTH_AMERICA
        );
        scenario.gameState.setTerritories(List.of(
                scenario.attackingTerritory,
                scenario.defendingTerritory,
                unownedTerritory
        ));

        List<Territory> targets =
                scenario.attackService.findAttackableTargets(
                        scenario.gameState);

        assertEquals(List.of(scenario.defendingTerritory), targets);
        EasyMock.verify(scenario.random);
    }

    @Test
    void findAttackableTargets_rejectsWrongPhase() {
        AttackScenario scenario = createAttackScenario(
                GamePhase.REINFORCEMENT,
                4,
                2,
                new int[]{}
        );
        Territory friendlyTerritory = new Territory(
                "Ontario",
                scenario.attacker,
                3,
                Continent.NORTH_AMERICA
        );
        scenario.attacker.addControlledTerritory(friendlyTerritory);
        scenario.gameState.setTerritories(List.of(
                scenario.attackingTerritory,
                friendlyTerritory
        ));

        assertThrows(
                IllegalStateException.class,
                () -> scenario.attackService.findAttackableTargets(
                        scenario.gameState
                )
        );
        EasyMock.verify(scenario.random);
    }

    @Test
    void findValidAttackingTerritories_returnsAdjacentOwnedSources() {
        AttackScenario scenario = createAttackScenario(
                GamePhase.ATTACK,
                4,
                2,
                new int[]{}
        );
        Territory secondSource = new Territory(
                "Ontario",
                scenario.attacker,
                3,
                Continent.NORTH_AMERICA
        );
        Territory nonAdjacentSource = new Territory(
                "Brazil",
                scenario.attacker,
                5,
                Continent.SOUTH_AMERICA
        );
        scenario.attacker.addControlledTerritory(secondSource);
        scenario.attacker.addControlledTerritory(nonAdjacentSource);
        scenario.gameState.setTerritories(List.of(
                scenario.attackingTerritory,
                secondSource,
                nonAdjacentSource,
                scenario.defendingTerritory
        ));

        List<Territory> sources =
                scenario.attackService.findValidAttackingTerritories(
                        scenario.gameState,
                        scenario.defendingTerritory
                );

        assertEquals(
                List.of(scenario.attackingTerritory, secondSource),
                sources
        );
        EasyMock.verify(scenario.random);
    }

    @Test
    void findValidAttackingTerritories_rejectsWrongPhase() {
        AttackScenario scenario = createAttackScenario(
                GamePhase.REINFORCEMENT,
                4,
                2,
                new int[]{}
        );

        assertThrows(
                IllegalStateException.class,
                () -> scenario.attackService.findValidAttackingTerritories(
                        scenario.gameState,
                        scenario.defendingTerritory
                )
        );
        EasyMock.verify(scenario.random);
    }

    @Test
    void maximumDice_respectsArmyAndRiskLimits() {
        AttackScenario scenario = createAttackScenario(
                GamePhase.ATTACK,
                5,
                4,
                new int[]{}
        );

        assertEquals(
                3,
                scenario.attackService.maximumAttackerDice(
                        scenario.attackingTerritory)
        );
        assertEquals(
                2,
                scenario.attackService.maximumDefenderDice(
                        scenario.defendingTerritory)
        );
        EasyMock.verify(scenario.random);
    }

        @Test
        void maximumDefenderDice_returnsOneForOneArmy() {
                Territory territory = new Territory(
                                "Eastern United States",
                                null,
                                1,
                                Continent.NORTH_AMERICA
                );
                AttackService attackService = new AttackService();

                assertEquals(1, attackService.maximumDefenderDice(territory));
        }

    @Test
    void maximumAttackerDice_rejectsTerritoryWithOneArmy() {
        Territory territory = new Territory(
                "Western United States",
                null,
                1,
                Continent.NORTH_AMERICA
        );
        AttackService attackService = new AttackService();

        assertThrows(
                IllegalArgumentException.class,
                () -> attackService.maximumAttackerDice(territory)
        );
    }

        @Test
        void maximumAttackerDice_returnsOneForTwoArmies() {
                Territory territory = new Territory(
                                "Western United States",
                                null,
                                2,
                                Continent.NORTH_AMERICA
                );
                AttackService attackService = new AttackService();

                assertEquals(1, attackService.maximumAttackerDice(territory));
        }

    @Test
    void defaultConstructor_initializesService() {
        AttackService attackService = new AttackService();

        assertNotNull(attackService);
    }

    @Test
    void maximumDefenderDice_rejectsTerritoryWithNoArmies() {
        Territory territory = new Territory(
                "Eastern United States",
                null,
                0,
                Continent.NORTH_AMERICA
        );
        AttackService attackService = new AttackService();

        assertThrows(
                IllegalArgumentException.class,
                () -> attackService.maximumDefenderDice(territory)
        );
    }

    @Test
    void executeAttackRound_rejectsNullGameState() {
        AttackScenario scenario = createAttackScenario(
                GamePhase.ATTACK,
                4,
                2,
                new int[]{}
        );

        assertThrows(
                NullPointerException.class,
                () -> scenario.attackService.executeAttackRound(
                        null,
                        scenario.attackingTerritory,
                        scenario.defendingTerritory,
                        1,
                        1
                )
        );
        EasyMock.verify(scenario.random);
    }

    @Test
    void completeConquest_rejectsMissingPendingConquest() {
        AttackScenario scenario = createAttackScenario(
                GamePhase.ATTACK,
                4,
                2,
                new int[]{}
        );

        assertThrows(
                IllegalStateException.class,
                () -> scenario.attackService.completeConquest(
                        scenario.gameState,
                        1
                )
        );
        EasyMock.verify(scenario.random);
    }

    @Test
    void executeAttackRound_rejectsMissingCurrentPlayer() {
        AttackScenario scenario = createAttackScenario(
                GamePhase.ATTACK,
                4,
                2,
                new int[]{}
        );
        scenario.gameState.setCurrentPlayer(null);

        assertThrows(
                IllegalStateException.class,
                () -> scenario.attackService.executeAttackRound(
                        scenario.gameState,
                        scenario.attackingTerritory,
                        scenario.defendingTerritory,
                        1,
                        1
                )
        );
        EasyMock.verify(scenario.random);
    }

    @Test
    void executeAttackRound_rejectsWrongPhase() {
        AttackScenario scenario = createAttackScenario(
                GamePhase.REINFORCEMENT,
                4,
                2,
                new int[]{}
        );

        assertThrows(
                IllegalStateException.class,
                () -> scenario.attackService.executeAttackRound(
                        scenario.gameState,
                        scenario.attackingTerritory,
                        scenario.defendingTerritory,
                        1,
                        1
                )
        );
        EasyMock.verify(scenario.random);
    }

    @Test
    void executeAttackRound_rejectsFinishedGame() {
        AttackScenario scenario = createAttackScenario(
                GamePhase.ATTACK,
                4,
                2,
                new int[]{}
        );
        scenario.gameState.finishGame(scenario.gameState.getCurrentPlayer());

        assertThrows(
                IllegalStateException.class,
                () -> scenario.attackService.executeAttackRound(
                        scenario.gameState,
                        scenario.attackingTerritory,
                        scenario.defendingTerritory,
                        1,
                        1
                )
        );
        EasyMock.verify(scenario.random);
    }

    @Test
    void executeAttackRound_rejectsEndgamePhase() {
        AttackScenario scenario = createAttackScenario(
                GamePhase.ENDGAME,
                4,
                2,
                new int[]{}
        );

        assertThrows(
                IllegalStateException.class,
                () -> scenario.attackService.executeAttackRound(
                        scenario.gameState,
                        scenario.attackingTerritory,
                        scenario.defendingTerritory,
                        1,
                        1
                )
        );
        EasyMock.verify(scenario.random);
    }

    @Test
    void executeAttackRound_rejectsNonCurrentPlayerTerritory() {
        AttackScenario scenario = createAttackScenario(
                GamePhase.ATTACK,
                4,
                2,
                new int[]{}
        );
        scenario.gameState.setCurrentPlayer(scenario.defender);

        assertThrows(
                IllegalArgumentException.class,
                () -> scenario.attackService.executeAttackRound(
                        scenario.gameState,
                        scenario.attackingTerritory,
                        scenario.defendingTerritory,
                        1,
                        1
                )
        );
        EasyMock.verify(scenario.random);
    }

    @Test
    void executeAttackRound_appliesAttackerLosses() {
        AttackScenario scenario = createAttackScenario(
                GamePhase.ATTACK,
                4,
                2,
                new int[]{0, 5}
        );

        BattleResult result = scenario.attackService.executeAttackRound(
                scenario.gameState,
                scenario.attackingTerritory,
                scenario.defendingTerritory,
                1,
                1
        );

        assertEquals(1, result.getAttackerLosses());
        assertEquals(List.of(1), result.getAttackerRolls());
        assertEquals(List.of(6), result.getDefenderRolls());
        assertEquals(3, scenario.attackingTerritory.getArmyCount());
        assertEquals(2, scenario.defendingTerritory.getArmyCount());
        EasyMock.verify(scenario.random);
    }

    @Test
    void executeAttackRound_appliesDefenderLosses() {
        AttackScenario scenario = createAttackScenario(
                GamePhase.ATTACK,
                4,
                2,
                new int[]{5, 0}
        );

        BattleResult result = scenario.attackService.executeAttackRound(
                scenario.gameState,
                scenario.attackingTerritory,
                scenario.defendingTerritory,
                1,
                1
        );

        assertEquals(1, result.getDefenderLosses());
        assertEquals(4, scenario.attackingTerritory.getArmyCount());
        assertEquals(1, scenario.defendingTerritory.getArmyCount());
        EasyMock.verify(scenario.random);
    }

    @Test
    void executeAttackRound_appliesLossesExactlyOnce() {
        AttackScenario scenario = createAttackScenario(
                GamePhase.ATTACK,
                4,
                2,
                new int[]{5, 0, 4, 1}
        );

        BattleResult result = scenario.attackService.executeAttackRound(
                scenario.gameState,
                scenario.attackingTerritory,
                scenario.defendingTerritory,
                2,
                2
        );

        assertEquals(1, result.getAttackerLosses());
        assertEquals(1, result.getDefenderLosses());
        assertEquals(3, scenario.attackingTerritory.getArmyCount());
        assertEquals(1, scenario.defendingTerritory.getArmyCount());
        EasyMock.verify(scenario.random);
    }

    @Test
    void executeAttackRound_storesPendingConquestAtZeroDefenders() {
        AttackScenario scenario = createAttackScenario(
                GamePhase.ATTACK,
                4,
                1,
                new int[]{5, 0}
        );

        scenario.attackService.executeAttackRound(
                scenario.gameState,
                scenario.attackingTerritory,
                scenario.defendingTerritory,
                1,
                1
        );

        assertEquals(0, scenario.defendingTerritory.getArmyCount());
        assertTrue(scenario.attackService.requiresConquestMove(
                scenario.defendingTerritory
        ));
        assertTrue(scenario.gameState.isConquestMoveRequired());
        assertSame(
                scenario.attackingTerritory,
                scenario.gameState.getPendingConquest().getSource()
        );
        assertSame(
                scenario.defendingTerritory,
                scenario.gameState.getPendingConquest().getDestination()
        );
        assertEquals(
                1,
                scenario.gameState.getPendingConquest()
                        .getMinimumArmiesToMove()
        );
        assertEquals(
                3,
                scenario.gameState.getPendingConquest()
                        .getMaximumArmiesToMove()
        );
        EasyMock.verify(scenario.random);
    }

        @Test
        void requiresConquestMove_falseWhenDefendingTerritoryStillHasArmies() {
                Territory territory = new Territory(
                                "Eastern United States",
                                null,
                                1,
                                Continent.NORTH_AMERICA
                );
                AttackService attackService = new AttackService();

                assertFalse(attackService.requiresConquestMove(territory));
        }

    @Test
    void executeAttackRound_blocksAdditionalAttackWhileConquestMovePending() {
        AttackScenario scenario = createAttackScenario(
                GamePhase.ATTACK,
                4,
                1,
                new int[]{5, 0, 5, 0}
        );
        Territory secondDefendingTerritory = new Territory(
                "Alberta",
                scenario.defender,
                1,
                Continent.NORTH_AMERICA
        );
        scenario.defender.addControlledTerritory(secondDefendingTerritory);
        scenario.gameState.setTerritories(List.of(
                scenario.attackingTerritory, scenario.defendingTerritory,
                secondDefendingTerritory));

        scenario.attackService.executeAttackRound(
                scenario.gameState,
                scenario.attackingTerritory,
                scenario.defendingTerritory,
                1,
                1
        );

        assertThrows(
                IllegalStateException.class,
                () -> scenario.attackService.executeAttackRound(
                        scenario.gameState,
                        scenario.attackingTerritory,
                        secondDefendingTerritory,
                        1,
                        1
                )
        );

        scenario.attackService.completeConquest(scenario.gameState, 1);
        assertFalse(scenario.gameState.isConquestMoveRequired());

        scenario.attackService.executeAttackRound(
                scenario.gameState,
                scenario.attackingTerritory,
                secondDefendingTerritory,
                1,
                1
        );
        EasyMock.verify(scenario.random);
    }

    @Test
    void completeConquest_transfersOwnership() {
        AttackScenario scenario = createPendingConquestScenario();

        scenario.attackService.completeConquest(scenario.gameState, 3);

        assertSame(scenario.attacker, scenario.defendingTerritory.getOwner());
        EasyMock.verify(scenario.random);
    }

    @Test
    void completeConquest_rejectsWrongPhase() {
        AttackScenario scenario = createPendingConquestScenario();
        scenario.gameState.setCurrentPhase(GamePhase.REINFORCEMENT);

        assertThrows(
                IllegalStateException.class,
                () -> scenario.attackService.completeConquest(
                        scenario.gameState,
                        3
                )
        );
        EasyMock.verify(scenario.random);
    }

    @Test
    void completeConquest_updatesBothPlayersTerritoryLists() {
        AttackScenario scenario = createPendingConquestScenario();

        scenario.attackService.completeConquest(scenario.gameState, 3);

        assertTrue(scenario.attacker.getControlledTerritories()
                .contains(scenario.defendingTerritory));
        assertFalse(scenario.defender.getControlledTerritories()
                .contains(scenario.defendingTerritory));
        EasyMock.verify(scenario.random);
    }

    @Test
    void completeConquest_movesRequestedArmies() {
        AttackScenario scenario = createPendingConquestScenario();

        scenario.attackService.completeConquest(scenario.gameState, 4);

        assertEquals(2, scenario.attackingTerritory.getArmyCount());
        assertEquals(4, scenario.defendingTerritory.getArmyCount());
        EasyMock.verify(scenario.random);
    }

    @Test
    void completeConquest_requiresFinalAttackDiceMinimum() {
        AttackScenario scenario = createPendingConquestScenario();

        assertEquals(
                3,
                scenario.gameState.getPendingConquest()
                        .getMinimumArmiesToMove()
        );
        assertFalse(scenario.attackService.canCompleteConquest(
                scenario.gameState,
                2
        ));
        assertThrows(
                IllegalArgumentException.class,
                () -> scenario.attackService.completeConquest(
                        scenario.gameState,
                        2
                )
        );
        EasyMock.verify(scenario.random);
    }

    @Test
    void completeConquest_leavesOneArmyBehind() {
        AttackScenario scenario = createPendingConquestScenario();

        scenario.attackService.completeConquest(scenario.gameState, 5);

        assertEquals(1, scenario.attackingTerritory.getArmyCount());
        EasyMock.verify(scenario.random);
    }

    @Test
    void completeConquest_rejectsTooFewArmies() {
        AttackScenario scenario = createPendingConquestScenario();

        assertThrows(
                IllegalArgumentException.class,
                () -> scenario.attackService.completeConquest(
                        scenario.gameState,
                        1
                )
        );
        assertNotNull(scenario.gameState.getPendingConquest());
        EasyMock.verify(scenario.random);
    }

    @Test
    void completeConquest_rejectsTooManyArmies() {
        AttackScenario scenario = createPendingConquestScenario();

        assertThrows(
                IllegalArgumentException.class,
                () -> scenario.attackService.completeConquest(
                        scenario.gameState,
                        6
                )
        );
        assertNotNull(scenario.gameState.getPendingConquest());
        EasyMock.verify(scenario.random);
    }

    @Test
    void completeConquest_rejectsTerritoryWithDefendingArmies() {
        AttackScenario scenario = createPendingConquestScenario();
        scenario.defendingTerritory.setArmyCount(1);

        assertThrows(
                IllegalArgumentException.class,
                () -> scenario.attackService.completeConquest(
                        scenario.gameState,
                        3
                )
        );
        assertSame(
                scenario.defender,
                scenario.defendingTerritory.getOwner()
        );
        EasyMock.verify(scenario.random);
    }

    @Test
    void completeConquest_clearsPendingConquest() {
        AttackScenario scenario = createPendingConquestScenario();

        scenario.attackService.completeConquest(scenario.gameState, 3);

        assertNull(scenario.gameState.getPendingConquest());
        assertFalse(scenario.gameState.isConquestMoveRequired());
        EasyMock.verify(scenario.random);
    }

    @Test
    void canCompleteConquest_rejectsWrongPhase() {
        AttackScenario scenario = createPendingConquestScenario();
        scenario.gameState.setCurrentPhase(GamePhase.FORTIFY);

        assertFalse(scenario.attackService.canCompleteConquest(
                scenario.gameState,
                3
        ));
        EasyMock.verify(scenario.random);
    }

    @Test
    void canCompleteConquest_rejectsNullGameState() {
        AttackScenario scenario = createPendingConquestScenario();

        assertFalse(scenario.attackService.canCompleteConquest(null, 3));
        EasyMock.verify(scenario.random);
    }

    @Test
    void canCompleteConquest_rejectsFinishedGame() {
        AttackScenario scenario = createPendingConquestScenario();
        scenario.gameState.finishGame(scenario.gameState.getCurrentPlayer());

        assertFalse(scenario.attackService.canCompleteConquest(
                scenario.gameState,
                3
        ));
        EasyMock.verify(scenario.random);
    }

    @Test
    void canCompleteConquest_rejectsMissingPendingConquest() {
        AttackScenario scenario = createAttackScenario(
                GamePhase.ATTACK,
                4,
                2,
                new int[]{}
        );

        assertFalse(scenario.attackService.canCompleteConquest(
                scenario.gameState,
                3
        ));
        EasyMock.verify(scenario.random);
    }

    @Test
    void canCompleteConquest_rejectsWrongCurrentPlayer() {
        AttackScenario scenario = createPendingConquestScenario();
        scenario.gameState.setCurrentPlayer(scenario.defender);

        assertFalse(scenario.attackService.canCompleteConquest(
                scenario.gameState,
                3
        ));
        EasyMock.verify(scenario.random);
    }

    private AttackScenario createPendingConquestScenario() {
        AttackScenario scenario = createAttackScenario(
                GamePhase.ATTACK,
                6,
                1,
                new int[]{5, 4, 3, 0}
        );
        scenario.attackService.executeAttackRound(
                scenario.gameState,
                scenario.attackingTerritory,
                scenario.defendingTerritory,
                3,
                1
        );
        return scenario;
    }

    private AttackScenario createAttackScenario(
            final GamePhase phase,
            final int attackingArmies,
            final int defendingArmies,
            final int[] randomResults
    ) {
        Random random = EasyMock.createMock(Random.class);
        for (int randomResult : randomResults) {
            EasyMock.expect(random.nextInt(6)).andReturn(randomResult);
        }
        EasyMock.replay(random);

        Player attacker = new Player(
                1,
                "A",
                PlayerColor.RED,
                0,
                new ArrayList<>()
        );
        Player defender = new Player(
                2,
                "B",
                PlayerColor.BLUE,
                0,
                new ArrayList<>()
        );
        Territory attackingTerritory = new Territory(
                "Western United States",
                attacker,
                attackingArmies,
                Continent.NORTH_AMERICA
        );
        Territory defendingTerritory = new Territory(
                "Eastern United States",
                defender,
                defendingArmies,
                Continent.NORTH_AMERICA
        );
        attacker.addControlledTerritory(attackingTerritory);
        defender.addControlledTerritory(defendingTerritory);

        GameState gameState = new GameState();
        gameState.setCurrentPlayer(attacker);
        gameState.setCurrentPhase(phase == GamePhase.ENDGAME
                ? GamePhase.ATTACK : phase);
        gameState.setPlayers(List.of(attacker, defender));
        gameState.setActivePlayers(List.of(attacker, defender));
        gameState.setTurnOrder(List.of(attacker, defender));
        gameState.setTerritories(List.of(
                attackingTerritory,
                defendingTerritory
        ));
        if (phase == GamePhase.ENDGAME) {
            gameState.finishGame(gameState.getCurrentPlayer());
        }
        AttackService attackService = new AttackService(
                new TerritoryAdjacencyService(),
                new DiceService(random)
        );
        return new AttackScenario(
                attackService,
                random,
                gameState,
                attacker,
                defender,
                attackingTerritory,
                defendingTerritory
        );
    }

    private static final class AttackScenario {
        private final AttackService attackService;
        private final Random random;
        private final GameState gameState;
        private final Player attacker;
        private final Player defender;
        private final Territory attackingTerritory;
        private final Territory defendingTerritory;

        AttackScenario(
                final AttackService newAttackService,
                final Random newRandom,
                final GameState newGameState,
                final Player newAttacker,
                final Player newDefender,
                final Territory newAttackingTerritory,
                final Territory newDefendingTerritory
        ) {
            attackService = newAttackService;
            random = newRandom;
            gameState = newGameState;
            attacker = newAttacker;
            defender = newDefender;
            attackingTerritory = newAttackingTerritory;
            defendingTerritory = newDefendingTerritory;
        }
    }

}

