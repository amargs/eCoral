package org.amargs.chorusdeck.index;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import org.amargs.chorusdeck.liturgy.Lectionary;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public record SongCfg(
        int id,
        String title,
        List<String> content,
        String bookId,
        String titleAlt,
        List<String> contentAlt,
        String lang,
        String langAlt,
        String defaultLyrics,
        List<String> verseSeasons,
        List<String> verseSundays,
        List<String> moments,
        List<String> seasons,
        List<String> repertoire,
        List<String> themes) {

    public static final Set<String> LANGUAGES = Set.of("pt", "en", "es", "fr", "la");

    public static final List<String> SEASONS = List.of(
            "comum", "advento", "natal", "quaresma", "ramos", "pascoa", "pentecostes");

    public static final List<String> MOMENTS = List.of(
            "entrada", "ritoPenitencial", "gloria", "aleluia", "dons", "santo", "paiNosso",
            "cordeiro", "comunhao", "acaoDeGracas", "final");

    public static final List<String> REPERTOIRE = List.of("escutismo", "taize", "infancia", "jovens", "oracao");

    public SongCfg {
        if (titleAlt != null) {
            titleAlt = titleAlt.strip();
            if (titleAlt.isEmpty()) {
                titleAlt = null;
            }
        }
        if (contentAlt != null && contentAlt.isEmpty()) {
            contentAlt = null;
        }
        if (contentAlt == null) {
            lang = null;
            langAlt = null;
            defaultLyrics = null;
        } else {
            if (lang == null || !LANGUAGES.contains(lang)) {
                lang = "pt";
            }
            if (langAlt == null || !LANGUAGES.contains(langAlt) || langAlt.equals(lang)) {
                langAlt = "la".equals(lang) ? "pt" : "la";
            }
            if (!"contentAlt".equals(defaultLyrics)) {
                defaultLyrics = null;
            }
        }
        verseSeasons = seasons(verseSeasons);
        verseSundays = sundays(verseSundays);
        if (verseSeasons != null && verseSundays != null) {
            throw new IllegalArgumentException("Um cântico muda com o tempo ou com o domingo.");
        }
        int rows = rows(content, contentAlt);
        if (verseSeasons != null && verseSeasons.size() != rows) {
            throw new IllegalArgumentException("Cada caixa de texto precisa de um tempo.");
        }
        if (verseSundays != null && verseSundays.size() != rows) {
            throw new IllegalArgumentException("Cada caixa de texto precisa de um domingo.");
        }
        moments = known(moments, MOMENTS, "O momento não é conhecido.");
        seasons = known(seasons, SEASONS, "O tempo não é conhecido.");
        repertoire = known(repertoire, REPERTOIRE, "O repertório não é conhecido.");
        themes = themes(themes);
    }

    public SongCfg(
            int id,
            String title,
            List<String> content,
            String bookId,
            String titleAlt,
            List<String> contentAlt,
            String lang,
            String langAlt,
            String defaultLyrics,
            List<String> verseSeasons,
            List<String> verseSundays) {
        this(id, title, content, bookId, titleAlt, contentAlt, lang, langAlt, defaultLyrics,
                verseSeasons, verseSundays, null, null, null, null);
    }

    public SongCfg(int id, String title, List<String> content) {
        this(id, title, content, null, null, null, null, null, null, null, null);
    }

    public SongCfg(int id, String title, List<String> content, String bookId) {
        this(id, title, content, bookId, null, null, null, null, null, null, null);
    }

    public SongCfg(
            int id,
            String title,
            List<String> content,
            String bookId,
            String titleAlt,
            List<String> contentAlt) {
        this(id, title, content, bookId, titleAlt, contentAlt, null, null, null, null, null);
    }

    public SongCfg(
            int id,
            String title,
            List<String> content,
            String bookId,
            String titleAlt,
            List<String> contentAlt,
            String lang,
            String langAlt) {
        this(id, title, content, bookId, titleAlt, contentAlt, lang, langAlt, null, null, null);
    }

    public SongCfg(
            int id,
            String title,
            List<String> content,
            String bookId,
            String titleAlt,
            List<String> contentAlt,
            String lang,
            String langAlt,
            String defaultLyrics) {
        this(id, title, content, bookId, titleAlt, contentAlt, lang, langAlt, defaultLyrics, null, null);
    }

    /** The verses a deck uses when the request does not choose a language. The text-box marks stay. */
    public SongCfg prepared() {
        if (!"contentAlt".equals(defaultLyrics) || contentAlt == null || contentAlt.isEmpty()) {
            return this;
        }
        int rows = contentAlt.size();
        return new SongCfg(
                id,
                title,
                List.copyOf(contentAlt),
                bookId,
                titleAlt,
                null,
                null,
                null,
                null,
                sized(verseSeasons, rows),
                sized(verseSundays, rows),
                moments,
                seasons,
                repertoire,
                themes);
    }

    /**
     * The same song after a re-index or a new songbook number.
     * Text-box marks stay when they still line up with the verses.
     */
    public SongCfg retain(int id, String title, List<String> content, String bookId) {
        int rows = content == null ? 0 : content.size();
        List<String> seasons = sized(verseSeasons, rows);
        List<String> sundays = seasons == null ? sized(verseSundays, rows) : null;
        List<String> alt = contentAlt;
        String keptLang = lang;
        String keptLangAlt = langAlt;
        String keptDefault = defaultLyrics;
        if ((seasons != null || sundays != null) && alt != null && alt.size() != rows) {
            alt = null;
            keptLang = null;
            keptLangAlt = null;
            keptDefault = null;
        }
        return new SongCfg(
                id, title, content, bookId, titleAlt, alt, keptLang, keptLangAlt, keptDefault, seasons, sundays,
                moments, this.seasons, repertoire, themes);
    }

    /** The same folding Cancioneiro uses to search a title. Espírito and espirito are one theme. */
    public static String fold(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        String folded = Normalizer.normalize(value.toLowerCase(Locale.ROOT), Normalizer.Form.NFD);
        return folded.replaceAll("\\p{M}", "");
    }

    private static List<String> sized(List<String> marks, int rows) {
        if (marks == null || marks.size() != rows) {
            return null;
        }
        return marks;
    }

    private static int rows(List<String> content, List<String> contentAlt) {
        int primary = content == null ? 0 : content.size();
        int alt = contentAlt == null ? 0 : contentAlt.size();
        return Math.max(primary, alt);
    }

    private static List<String> seasons(List<String> raw) {
        if (raw == null || raw.isEmpty()) {
            return null;
        }
        List<String> marks = new ArrayList<>();
        for (String mark : raw) {
            if (mark == null || mark.isBlank() || !SEASONS.contains(mark)) {
                throw new IllegalArgumentException("O tempo não é conhecido.");
            }
            marks.add(mark);
        }
        return List.copyOf(marks);
    }

    private static List<String> sundays(List<String> raw) {
        if (raw == null || raw.isEmpty()) {
            return null;
        }
        List<String> marks = new ArrayList<>();
        for (String mark : raw) {
            if (mark == null || mark.isBlank() || Lectionary.find(mark) == null) {
                throw new IllegalArgumentException("Este domingo não faz parte do ano litúrgico.");
            }
            marks.add(mark);
        }
        return List.copyOf(marks);
    }

    private static List<String> known(List<String> raw, List<String> allowed, String error) {
        if (raw == null || raw.isEmpty()) {
            return null;
        }
        Set<String> found = new LinkedHashSet<>();
        for (String mark : raw) {
            if (mark == null || mark.isBlank()) {
                continue;
            }
            String id = mark.strip();
            if (!allowed.contains(id)) {
                throw new IllegalArgumentException(error);
            }
            found.add(id);
        }
        if (found.isEmpty()) {
            return null;
        }
        List<String> ordered = new ArrayList<>();
        for (String id : allowed) {
            if (found.contains(id)) {
                ordered.add(id);
            }
        }
        return List.copyOf(ordered);
    }

    /** Keeps the first spelling of each folded theme. An empty list stays absent. */
    private static List<String> themes(List<String> raw) {
        if (raw == null || raw.isEmpty()) {
            return null;
        }
        LinkedHashMap<String, String> kept = new LinkedHashMap<>();
        for (String theme : raw) {
            if (theme == null) {
                continue;
            }
            String label = theme.strip();
            String id = fold(label);
            if (id.isEmpty()) {
                continue;
            }
            kept.putIfAbsent(id, label);
        }
        return kept.isEmpty() ? null : List.copyOf(kept.values());
    }
}
