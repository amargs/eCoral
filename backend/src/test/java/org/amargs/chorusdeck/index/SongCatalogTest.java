package org.amargs.chorusdeck.index;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SongCatalogTest {

    private static final ObjectMapper JSON = new ObjectMapper();

    @Test
    void aNewSongGetsTheNextIdAndLeavesTheOthers() throws Exception {
        List<SongCfg> songs = List.of(
                new SongCfg(2, "Já estava", List.of("verso"), "4"),
                new SongCfg(7, "Outro", List.of("verso"), "A1"));
        SongCatalog.Saved saved = SongCatalog.save(songs, body(null, "Novo cântico", "118", List.of("linha", "  ", "**refrão**")));

        assertEquals(8, saved.song().id());
        assertEquals("Novo cântico", saved.song().title());
        assertEquals(List.of("linha", "**refrão**"), saved.song().content());
        assertEquals("118", saved.song().bookId());
        assertEquals(songs, saved.songs().subList(0, 2));
        assertEquals(saved.song(), saved.songs().get(2));
    }

    @Test
    void anEditKeepsTheIdAndTheNeighbours() throws Exception {
        List<SongCfg> songs = List.of(
                new SongCfg(2, "Já estava", List.of("verso"), "4"),
                new SongCfg(7, "Outro", List.of("verso"), "A1"),
                new SongCfg(9, "Depois", List.of("verso"), "RP3"));
        SongCatalog.Saved saved = SongCatalog.save(songs, body(7, "Outro, corrigido", "", List.of()));

        assertEquals(7, saved.song().id());
        assertEquals("Outro, corrigido", saved.song().title());
        assertEquals(List.of(), saved.song().content());
        assertNull(saved.song().bookId());
        assertEquals(songs.get(0), saved.songs().get(0));
        assertEquals(songs.get(2), saved.songs().get(2));
    }

    @Test
    void aBlankTitleOrAnUnknownIdIsRefused() throws Exception {
        List<SongCfg> songs = List.of(new SongCfg(1, "A festa", List.of("verso"), "2"));
        IllegalArgumentException blank = assertThrows(
                IllegalArgumentException.class,
                () -> SongCatalog.save(songs, body(null, "  ", "2", List.of("verso"))));
        assertEquals("O cântico precisa de um título.", blank.getMessage());
        IllegalArgumentException unknown = assertThrows(
                IllegalArgumentException.class,
                () -> SongCatalog.save(songs, body(4, "Novo", "2", List.of("verso"))));
        assertEquals("Cântico desconhecido.", unknown.getMessage());
        assertEquals(songs, List.copyOf(songs));
    }

    @Test
    void anAlternativeTitleAndASecondLanguageAreStoredAndCanBeCleared() throws Exception {
        List<SongCfg> songs = List.of(new SongCfg(2, "Já estava", List.of("verso"), "4"));
        ObjectNode created = body(null, "Pelos caminhos", "12", List.of("um", "dois"));
        created.put("titleAlt", "  Per viam  ");
        created.set("contentAlt", JSON.valueToTree(List.of("unus", "  ", "duo")));
        SongCatalog.Saved saved = SongCatalog.save(songs, created);

        assertEquals("Per viam", saved.song().titleAlt());
        assertEquals(List.of("unus", "duo"), saved.song().contentAlt());
        assertEquals("pt", saved.song().lang());
        assertEquals("la", saved.song().langAlt());
        assertNull(saved.songs().get(0).titleAlt());

        ObjectNode named = body(saved.song().id(), "Pelos caminhos", "12", List.of("um", "dois"));
        named.put("titleAlt", "Per viam");
        named.set("contentAlt", JSON.valueToTree(List.of("unus", "duo")));
        named.put("lang", "en");
        named.put("langAlt", "fr");
        named.put("defaultLyrics", "contentAlt");
        SongCatalog.Saved withNames = SongCatalog.save(saved.songs(), named);
        assertEquals("en", withNames.song().lang());
        assertEquals("fr", withNames.song().langAlt());
        assertEquals("contentAlt", withNames.song().defaultLyrics());

        ObjectNode first = named.deepCopy();
        first.put("defaultLyrics", "content");
        assertNull(SongCatalog.save(withNames.songs(), first).song().defaultLyrics());

        ObjectNode badDefault = named.deepCopy();
        badDefault.put("defaultLyrics", "la");
        IllegalArgumentException notAColumn = assertThrows(
                IllegalArgumentException.class, () -> SongCatalog.save(withNames.songs(), badDefault));
        assertEquals("A língua por omissão tem de ser uma das línguas do cântico.", notAColumn.getMessage());

        ObjectNode same = named.deepCopy();
        same.put("langAlt", "en");
        IllegalArgumentException duplicate = assertThrows(
                IllegalArgumentException.class, () -> SongCatalog.save(withNames.songs(), same));
        assertEquals("As duas línguas têm de ser diferentes.", duplicate.getMessage());

        ObjectNode unknown = named.deepCopy();
        unknown.put("lang", "de");
        IllegalArgumentException bad = assertThrows(
                IllegalArgumentException.class, () -> SongCatalog.save(withNames.songs(), unknown));
        assertEquals(
                "A língua tem de ser português, inglês, espanhol, francês ou latim.",
                bad.getMessage());

        ObjectNode cleared = body(saved.song().id(), "Pelos caminhos", "12", List.of("um", "dois"));
        cleared.put("titleAlt", " ");
        cleared.set("contentAlt", JSON.valueToTree(List.of("  ")));
        SongCatalog.Saved again = SongCatalog.save(saved.songs(), cleared);
        assertNull(again.song().titleAlt());
        assertNull(again.song().contentAlt());
        assertNull(again.song().lang());
        assertNull(again.song().langAlt());
        assertNull(again.song().defaultLyrics());
        assertEquals(List.of("um", "dois"), again.song().content());
    }

    @Test
    void aSongVariesByTempoOrBySunday() throws Exception {
        ObjectNode tempo = body(null, "Aleluia Glória ao Senhor", "A5", List.of("**Aleluia.**\nPáscoa", "  ", "**Aleluia.**\nNatal"));
        tempo.set("verseSeasons", JSON.valueToTree(List.of("pascoa", "comum", "natal")));
        SongCatalog.Saved saved = SongCatalog.save(List.of(), tempo);
        assertEquals(List.of("**Aleluia.**\nPáscoa", "**Aleluia.**\nNatal"), saved.song().content());
        assertEquals(List.of("pascoa", "natal"), saved.song().verseSeasons());
        assertNull(saved.song().verseSundays());

        ObjectNode sunday = body(saved.song().id(), "Louvor a vós", "L1", List.of("Ano A", "Ano B"));
        sunday.set("verseSundays", JSON.valueToTree(List.of("lent-1/A", "lent-3/B")));
        SongCfg bySunday = SongCatalog.save(saved.songs(), sunday).song();
        assertNull(bySunday.verseSeasons());
        assertEquals(List.of("lent-1/A", "lent-3/B"), bySunday.verseSundays());

        ObjectNode both = sunday.deepCopy();
        both.set("verseSeasons", JSON.valueToTree(List.of("quaresma", "quaresma")));
        IllegalArgumentException mixed = assertThrows(
                IllegalArgumentException.class, () -> SongCatalog.save(List.of(bySunday), both));
        assertEquals("Um cântico muda com o tempo ou com o domingo.", mixed.getMessage());

        ObjectNode cleared = body(bySunday.id(), "Louvor a vós", "L1", List.of("Ano A", "Ano B"));
        assertNull(SongCatalog.save(List.of(bySunday), cleared).song().verseSundays());
    }

    @Test
    void marksAreStoredOnTheSongAndLeftOffWhenEmpty() throws Exception {
        SongCfg neighbour = new SongCfg(2, "Já estava", List.of("verso"), "4");
        ObjectNode body = body(null, "Cordeiro de Deus", "12", List.of("verso"));
        body.set("moments", JSON.valueToTree(List.of("comunhao", "cordeiro", "cordeiro")));
        body.set("seasons", JSON.valueToTree(List.of("quaresma")));
        body.set("celebrations", JSON.valueToTree(List.of("palm-sunday")));
        body.set("repertoire", JSON.valueToTree(List.of("infancia")));
        body.set("themes", JSON.valueToTree(List.of("  Espírito  ", "espirito", "Domingo de Ramos")));
        SongCatalog.Saved saved = SongCatalog.save(List.of(neighbour), body);

        assertEquals(3, saved.song().id());
        assertEquals(List.of("cordeiro", "comunhao"), saved.song().moments());
        assertEquals(List.of("quaresma"), saved.song().seasons());
        assertEquals(List.of("infancia"), saved.song().repertoire());
        assertEquals(List.of("Espírito", "Domingo de Ramos"), saved.song().themes());
        assertFalse(new ObjectMapper().writeValueAsString(saved.song()).contains("celebrations"));
        assertEquals(neighbour, saved.songs().get(0));

        ObjectNode again = body(2, "Já estava", "4", List.of("verso"));
        again.set("themes", JSON.valueToTree(List.of("espirito")));
        SongCatalog.Saved second = SongCatalog.save(saved.songs(), again);
        assertEquals(List.of("Espírito"), second.song().themes());
        assertEquals(saved.song(), second.songs().get(1));

        ObjectNode cleared = body(saved.song().id(), "Cordeiro de Deus", "12", List.of("verso"));
        SongCfg empty = SongCatalog.save(second.songs(), cleared).song();
        assertNull(empty.moments());
        assertNull(empty.seasons());
        assertNull(empty.repertoire());
        assertNull(empty.themes());
    }

    private static ObjectNode body(Integer id, String title, String bookId, List<String> content) throws Exception {
        ObjectNode body = JSON.createObjectNode();
        if (id != null) {
            body.put("id", id);
        }
        body.put("title", title);
        body.put("bookId", bookId);
        body.set("content", JSON.valueToTree(content));
        return body;
    }
}
