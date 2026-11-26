package org.amargs.chorusdeck.web;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.JsonNode;
import org.amargs.chorusdeck.deck.Cover;
import org.amargs.chorusdeck.deck.Estrofes;
import org.amargs.chorusdeck.deck.Season;
import org.amargs.chorusdeck.deck.SlideChoice;
import org.amargs.chorusdeck.deck.VerseBoxes;
import org.amargs.chorusdeck.deck.VerseContext;
import org.amargs.chorusdeck.index.SongCfg;
import org.amargs.chorusdeck.liturgy.Lectionary;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** The song-deck page's view of the index, and the generate body it posts. */
public final class SongDeckRequests {

    private SongDeckRequests() {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record SongView(
            int id,
            String title,
            String titleAlt,
            String bookId,
            boolean hasVerses,
            int verses,
            int versesAlt,
            String lang,
            String langAlt,
            String defaultLyrics,
            Estrofes.Plan estrofes,
            Estrofes.Plan estrofesAlt,
            List<String> verseSeasons,
            List<String> verseSundays,
            Map<String, String> verseSundayNames,
            Map<String, Estrofes.Plan> estrofesByMark,
            Map<String, Estrofes.Plan> estrofesAltByMark,
            List<String> moments,
            List<String> seasons,
            List<String> repertoire,
            List<String> themes) {
    }

    public record Ready(List<Integer> ids, Path output, Cover cover, List<SlideChoice> choices) {
    }

    public static List<SongView> songs(List<SongCfg> songs) {
        List<SongView> views = new ArrayList<>();
        for (SongCfg song : songs) {
            String bookId = song.bookId();
            if (bookId != null && bookId.isBlank()) {
                bookId = null;
            }
            int verses = song.content() == null ? 0 : song.content().size();
            int versesAlt = song.contentAlt() == null ? 0 : song.contentAlt().size();
            String titleAlt = song.titleAlt();
            if (titleAlt != null && titleAlt.isBlank()) {
                titleAlt = null;
            }
            String lang = versesAlt > 0 ? song.lang() : null;
            String langAlt = versesAlt > 0 ? song.langAlt() : null;
            String defaultLyrics = versesAlt > 0 ? song.defaultLyrics() : null;
            List<String> marks = song.verseSeasons() != null ? song.verseSeasons() : song.verseSundays();
            views.add(new SongView(
                    song.id(), song.title(), titleAlt, bookId,
                    verses > 0 || versesAlt > 0, verses, versesAlt, lang, langAlt, defaultLyrics,
                    marks == null ? Estrofes.plan(song.content(), bookId) : null,
                    marks == null ? Estrofes.plan(song.contentAlt(), bookId) : null,
                    song.verseSeasons(),
                    song.verseSundays(),
                    sundayNames(song.verseSundays()),
                    plans(song.content(), marks, bookId),
                    plans(song.contentAlt(), marks, bookId),
                    song.moments(),
                    song.seasons(),
                    song.repertoire(),
                    song.themes()));
        }
        return views;
    }

    public static Ready parse(JsonNode body, List<SongCfg> songs, Path directory) {
        if (body == null || !body.isObject()) {
            throw new IllegalArgumentException("The generate request must be an object.");
        }
        Picked picked = ids(body.get("ids"), songs);
        Cover cover = cover(body.get("cover"));
        Path folder = LocalFiles.folder(text(body, "directory"), directory);
        return new Ready(picked.ids(), LocalFiles.deckFile(text(body, "output"), folder), cover, picked.choices());
    }

    private record Picked(List<Integer> ids, List<SlideChoice> choices) {
    }

    private static Picked ids(JsonNode node, List<SongCfg> songs) {
        if (node == null || !node.isArray() || node.isEmpty()) {
            throw new IllegalArgumentException("A song deck needs at least one song.");
        }
        List<Integer> ids = new ArrayList<>();
        List<SlideChoice> choices = new ArrayList<>();
        for (JsonNode item : node) {
            int id;
            SlideChoice choice = null;
            if (item.isObject() && item.has("id")) {
                JsonNode idNode = item.get("id");
                if (!idNode.isIntegralNumber() || idNode.intValue() < 1) {
                    throw new IllegalArgumentException("Song ids start at 1.");
                }
                id = idNode.intValue();
                choice = SlideChoice.from(item);
            } else if (item.isIntegralNumber() && item.intValue() >= 1) {
                id = item.intValue();
            } else {
                throw new IllegalArgumentException("Song ids start at 1.");
            }
            SongCfg song = find(songs, id);
            SongCfg shown = SlideChoice.resolve(song, choice, VerseContext.NONE);
            if (shown != null && (shown.content() == null || shown.content().isEmpty())) {
                throw new IllegalArgumentException("Song " + id + " has no verses.");
            }
            ids.add(id);
            choices.add(choice);
        }
        return new Picked(ids, choices);
    }

    private static Map<String, String> sundayNames(List<String> sundays) {
        if (sundays == null) {
            return null;
        }
        Map<String, String> names = new LinkedHashMap<>();
        for (String sunday : sundays) {
            names.putIfAbsent(sunday, Lectionary.label(sunday));
        }
        return names;
    }

    private static Map<String, Estrofes.Plan> plans(List<String> verses, List<String> marks, String bookId) {
        if (marks == null || verses == null || verses.isEmpty()) {
            return null;
        }
        Map<String, Estrofes.Plan> plans = new LinkedHashMap<>();
        for (String mark : marks) {
            if (plans.containsKey(mark)) {
                continue;
            }
            Estrofes.Plan plan = Estrofes.plan(VerseBoxes.of(verses, marks, mark), bookId);
            if (plan != null) {
                plans.put(mark, plan);
            }
        }
        return plans.isEmpty() ? null : plans;
    }

    private static SongCfg find(List<SongCfg> songs, int id) {
        for (SongCfg song : songs) {
            if (song.id() == id) {
                return song;
            }
        }
        throw new IllegalArgumentException("Unknown song id: " + id);
    }

    private static Cover cover(JsonNode node) {
        if (node == null || node.isNull()) {
            return null;
        }
        if (!node.isObject()) {
            throw new IllegalArgumentException("The cover must be an object.");
        }
        String kind = text(node, "kind");
        if ("outro".equals(kind)) {
            return other(node);
        }
        if (kind != null && !"celebracao".equals(kind)) {
            throw new IllegalArgumentException("Cover kind must be celebracao or outro.");
        }
        String season = required(node, "season");
        String ano = required(node, "ano").toUpperCase(Locale.ROOT);
        String domingo = required(node, "domingo");
        String frase = optional(node, "frase");
        String versiculo = optional(node, "versiculo");
        if (!ano.equals("A") && !ano.equals("B") && !ano.equals("C")) {
            throw new IllegalArgumentException("ano must be A, B, or C.");
        }
        String layout = text(node, "layout");
        Season.resolve(season, layout);
        return new Cover(season, layout, domingo, frase, versiculo, ano);
    }

    private static Cover other(JsonNode node) {
        String layout = required(node, "layout", "An other cover requires a layout.");
        if (!Season.coverLayouts().contains(layout)) {
            throw new IllegalArgumentException("Unknown cover: " + layout);
        }
        String domingo = optional(node, "domingo");
        String header = optional(node, "header");
        String frase = optional(node, "frase");
        String versiculo = optional(node, "versiculo");
        Season.resolve("comum", layout);
        return new Cover("comum", layout, domingo, frase, versiculo, null, header);
    }

    private static String required(JsonNode node, String field) {
        return required(node, field, "A song deck cover requires season, ano, and domingo.");
    }

    private static String required(JsonNode node, String field, String message) {
        String value = text(node, field);
        if (value == null) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }

    private static String optional(JsonNode node, String field) {
        String value = text(node, field);
        return value == null ? "" : value;
    }

    private static String text(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull()) {
            return null;
        }
        String text = value.asText().trim();
        return text.isEmpty() ? null : text;
    }
}
