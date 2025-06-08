package backend.academy.bot.utils;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class BotCommandsTest {

    @Test
    void fromString_ValidCommand_ReturnsCorrectEnum() {
        assertEquals(BotCommands.START, BotCommands.fromString("/start"));
        assertEquals(BotCommands.HELP, BotCommands.fromString("/help"));
        assertEquals(BotCommands.TRACK, BotCommands.fromString("/track"));
        assertEquals(BotCommands.UNTRACK, BotCommands.fromString("/untrack"));
        assertEquals(BotCommands.LIST, BotCommands.fromString("/list"));
    }

    @Test
    void fromString_ValidCommandWithSpaces_ReturnsCorrectEnum() {
        assertEquals(BotCommands.START, BotCommands.fromString("  /start  "));
        assertEquals(BotCommands.HELP, BotCommands.fromString("   /help   "));
    }

    @Test
    void fromString_CaseInsensitive_ReturnsCorrectEnum() {
        assertEquals(BotCommands.START, BotCommands.fromString("/START"));
        assertEquals(BotCommands.HELP, BotCommands.fromString("/Help"));
        assertEquals(BotCommands.TRACK, BotCommands.fromString("/TRACK"));
    }

    @Test
    void fromString_InvalidCommand_ReturnsNull() {
        assertNull(BotCommands.fromString("/invalid"));
        assertNull(BotCommands.fromString("/unknown"));
        assertNull(BotCommands.fromString("not_a_command"));
        assertNull(BotCommands.fromString(""));
        assertNull(BotCommands.fromString(null));
    }

    @Test
    void fromString_AllValidCommands_ReturnCorrectEnums() {
        assertEquals(BotCommands.CREATE_TAG, BotCommands.fromString("/createtag"));
        assertEquals(BotCommands.LIST_TAGS, BotCommands.fromString("/listtags"));
        assertEquals(BotCommands.ADD_TAG, BotCommands.fromString("/addtag"));
        assertEquals(BotCommands.REMOVE_TAG, BotCommands.fromString("/removetag"));
        assertEquals(BotCommands.TAGS_FOR_LINK, BotCommands.fromString("/tagsforlink"));
    }

    @Test
    void commandAndDescriptionAreNotEmpty() {
        for (BotCommands cmd : BotCommands.values()) {
            assertNotNull(cmd.command());
            assertNotNull(cmd.description());
            assertFalse(cmd.command().isEmpty());
            assertFalse(cmd.description().isEmpty());
            assertTrue(cmd.command().startsWith("/"));
        }
    }

    @Test
    void allCommandsHaveUniqueCommandStrings() {
        BotCommands[] commands = BotCommands.values();
        for (int i = 0; i < commands.length; i++) {
            for (int j = i + 1; j < commands.length; j++) {
                assertNotEquals(
                        commands[i].command(),
                        commands[j].command(),
                        "Команды должны быть уникальными: " + commands[i] + " и " + commands[j]);
            }
        }
    }

    @Test
    void getCommand_ReturnsCorrectValues() {
        assertEquals("/start", BotCommands.START.command());
        assertEquals("/help", BotCommands.HELP.command());
        assertEquals("/track", BotCommands.TRACK.command());
        assertEquals("/untrack", BotCommands.UNTRACK.command());
        assertEquals("/list", BotCommands.LIST.command());
    }

    @Test
    void getDescription_ReturnsCorrectValues() {
        assertEquals("Начать работу в боте", BotCommands.START.description());
        assertEquals("Показать список команд", BotCommands.HELP.description());
        assertEquals("Добавить ссылку для отслеживания", BotCommands.TRACK.description());
        assertEquals("Удалить ссылку из отслеживания", BotCommands.UNTRACK.description());
        assertEquals("Показать список отслеживаемых ссылок", BotCommands.LIST.description());
    }

    @Test
    void fromString_PartialMatch_ReturnsNull() {
        assertNull(BotCommands.fromString("/star"));
        assertNull(BotCommands.fromString("/hel"));
        assertNull(BotCommands.fromString("start"));
        assertNull(BotCommands.fromString("help"));
    }

    @Test
    void fromString_WithExtraCharacters_ReturnsNull() {
        assertNull(BotCommands.fromString("/start123"));
        assertNull(BotCommands.fromString("/help_extra"));
        assertNull(BotCommands.fromString("prefix_/start"));
    }
}
