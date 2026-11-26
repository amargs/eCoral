export const COVERS = [
  { id: 'Capa - Tempo Comum', label: 'Tempo Comum', accent: 'accent1', season: 'comum' },
  { id: 'Capa - Advento', label: 'Advento', accent: 'accent2', season: 'advento', omitsGloria: true },
  { id: 'Capa - Natal', label: 'Natal', accent: 'accent4', season: 'natal' },
  { id: 'Capa - Quaresma', label: 'Quaresma', accent: 'accent2', season: 'quaresma', omitsGloria: true, lenten: true },
  { id: 'Capa - Domingo III Advento', label: 'Domingo III do Advento', accent: 'accent3', season: 'advento', omitsGloria: true },
  { id: 'Capa - Domingo IV Quaresma', label: 'Domingo IV da Quaresma', accent: 'accent3', season: 'quaresma', omitsGloria: true, lenten: true },
  { id: 'Capa - Ramos', label: 'Ramos', accent: 'accent5', season: 'ramos', omitsGloria: true, lenten: true },
  { id: 'Capa - Páscoa', label: 'Páscoa', accent: 'accent4', season: 'pascoa' },
  { id: 'Capa - Pentecostes', label: 'Pentecostes', accent: 'accent5', season: 'pentecostes' },
  { id: 'Capa - Solenidade', label: 'Solenidade', accent: 'accent4' },
  { id: 'Capa - Solenidade Pedro Paulo', label: 'Solenidade Pedro e Paulo', accent: 'accent5' },
  { id: 'Capa - Solenidade Paz', label: 'Paz', accent: 'accent6' },
  { id: 'Capa - Maria', label: 'Maria', accent: 'accent6' },
  { id: 'Capa - Taizé', label: 'Taizé' },
]

export const SEASONS = [
  { id: 'comum', label: 'Tempo Comum' },
  { id: 'advento', label: 'Advento' },
  { id: 'natal', label: 'Natal' },
  { id: 'quaresma', label: 'Quaresma' },
  { id: 'ramos', label: 'Ramos' },
  { id: 'pascoa', label: 'Páscoa' },
  { id: 'pentecostes', label: 'Pentecostes' },
]

/** Song tags. Ramos and Pentecostes are particular Sundays, not tempos. */
export const TAG_SEASONS = SEASONS.filter((season) => season.id !== 'ramos' && season.id !== 'pentecostes')

const SEASON_NAMES = Object.fromEntries(SEASONS.map((season) => [season.id, season.label]))

export function deckFileName(domingo, season, ano) {
  let label = (domingo || '').trim()
  const seasonName = SEASON_NAMES[season] || (season || '').trim()
  if (label.toLowerCase().startsWith('domingo') && seasonName
      && !label.toLowerCase().includes(seasonName.toLowerCase())) {
    label = `${label} ${seasonName}`
  }
  const year = (ano || '').trim().toUpperCase()
  return `${label} - Ano ${year}.pptx`.replace(/[\\/:*?"<>|]/g, '')
}

export function songControlName(action, song) {
  const text = (value) => typeof value === 'string' ? value.trim() : ''
  const title = text(song?.title)
  const alt = text(song?.titleAlt)
  const name = title && alt ? `${title} (${alt})` : (title || alt)
  return [action, text(song?.bookId), name].filter(Boolean).join(' ')
}

export const MOMENTS = [
  { id: 'entrada', label: 'Entrada' },
  { id: 'ritoPenitencial', label: 'Rito Penitencial' },
  { id: 'gloria', label: 'Glória' },
  { id: 'aleluia', label: 'Aclamação' },
  { id: 'dons', label: 'Apresentação dos dons' },
  { id: 'santo', label: 'Santo' },
  { id: 'paiNosso', label: 'Pai Nosso' },
  { id: 'cordeiro', label: 'Cordeiro' },
  { id: 'comunhao', label: 'Comunhão' },
  { id: 'acaoDeGracas', label: 'Ação de graças' },
  { id: 'final', label: 'Final' },
]

export const REPERTOIRE = [
  { id: 'escutismo', label: 'Escutismo' },
  { id: 'taize', label: 'Taizé' },
  { id: 'infancia', label: 'Infância' },
  { id: 'jovens', label: 'Jovens' },
  { id: 'oracao', label: 'Oração' },
]

export const ACCENTS = [
  { id: 'accent1', name: 'Verde', season: 'Tempo Comum', color: '#377D49' },
  { id: 'accent2', name: 'Roxo', season: 'Advento e Quaresma', color: '#A461AF' },
  { id: 'accent3', name: 'Rosa', season: 'Domingos Gaudate e Laetere', color: '#F99595' },
  { id: 'accent4', name: 'Dourado', season: 'Natal, Páscoa e solenidades', color: '#8C6A00' },
  { id: 'accent5', name: 'Vermelho', season: 'Ramos e Pentecostes', color: '#B92323' },
  { id: 'accent6', name: 'Azul', season: '', color: '#039BDF' },
]

export const THEME = {
  comum: '#377D49',
  advento: '#A461AF',
  quaresma: '#A461AF',
  rosa: '#F99595',
  natal: '#8C6A00',
  pascoa: '#8C6A00',
  ramos: '#B92323',
  pentecostes: '#B92323',
}

export function comingSunday(today = new Date()) {
  const date = new Date(today.getFullYear(), today.getMonth(), today.getDate())
  const delta = (7 - date.getDay()) % 7
  date.setDate(date.getDate() + delta)
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${date.getFullYear()}-${month}-${day}`
}

export function occasionFileName(title) {
  const label = (title || '').trim().replace(/[\\/:*?"<>|]/g, '')
  return label ? `${label}.pptx` : 'cânticos.pptx'
}

export const LANGUAGES = [
  { id: 'pt', label: 'Português' },
  { id: 'en', label: 'Inglês' },
  { id: 'es', label: 'Espanhol' },
  { id: 'fr', label: 'Francês' },
  { id: 'la', label: 'Latim' },
]

export function languageName(id) {
  return LANGUAGES.find((item) => item.id === id)?.label || ''
}

export function otherLanguage(taken) {
  return taken === 'la' ? 'pt' : 'la'
}

export function songText(song) {
  return `${song.bookId || ''} ${song.title || ''} ${song.titleAlt || ''}`.trim()
}

/** The language a new pick uses when the deck does not choose one. */
export function preferredLyrics(song) {
  const verses = song?.verses || 0
  const versesAlt = song?.versesAlt || 0
  if (song?.defaultLyrics === 'contentAlt' && versesAlt > 0) {
    return 'contentAlt'
  }
  if (verses > 0) {
    return 'content'
  }
  if (versesAlt > 0) {
    return 'contentAlt'
  }
  return 'content'
}

export function shownLyrics(song) {
  return song?.showLyrics || preferredLyrics(song)
}

/** The tempo or Sunday whose text boxes this deck is using. */
export function activeMark(song) {
  if (song?.verseSeasons?.length) return song.showTempo || 'comum'
  if (song?.verseSundays?.length) return song.showSunday || song.verseSundays[0]
  return ''
}

export function markLabel(song, mark = activeMark(song)) {
  if (!mark) return ''
  if (song?.verseSundays?.length) return song.verseSundayNames?.[mark] || mark
  return SEASONS.find((item) => item.id === mark)?.label || mark
}

/** The estrofe groups for the language, and the tempo or Sunday, the deck is using. */
export function shownPlan(song, mark) {
  if (!song) return null
  const alt = shownLyrics(song) === 'contentAlt'
  if (song.verseSeasons?.length || song.verseSundays?.length) {
    const key = mark || activeMark(song)
    const plans = alt ? song.estrofesAltByMark : song.estrofesByMark
    return key && plans ? plans[key] || null : null
  }
  return alt ? song.estrofesAlt || null : song.estrofes || null
}

/** The language now shown, when the song has two. */
export function languageLabel(song) {
  if (!song || (song.verses || 0) < 1 || (song.versesAlt || 0) < 1) return ''
  const alt = shownLyrics(song) === 'contentAlt'
  return languageName(alt ? song.langAlt : song.lang) || (alt ? 'Latim' : 'Português')
}

/** How many estrofes are included, when the song offers that choice. */
export function estrofeCountLabel(song, mark) {
  const rows = shownPlan(song, mark)?.rows?.map((row) => row.n) || []
  if (rows.length < 2) return ''
  const raw = song.showEstrofes
  let count = rows.length
  if (Array.isArray(raw)) {
    const picked = raw.filter((n) => rows.includes(n))
    count = picked.length ? picked.length : rows.length
  } else if (Number.isInteger(raw) && raw > 0 && raw < rows.length) {
    count = rows.filter((n) => n <= raw).length
  }
  if (count === rows.length) return 'Todas as estrofes'
  return count === 1 ? '1 estrofe' : `${count} estrofes`
}

/** The estrofes still included. Absent means every estrofe. */
export function keepEstrofes(song, chosen, mark) {
  const plan = shownPlan(song, mark)
  const rows = plan?.rows?.map((row) => row.n) || []
  if (!rows.length) return undefined
  let picked
  if (Array.isArray(chosen)) {
    picked = chosen.filter((n) => rows.includes(n))
  } else if (Number.isInteger(chosen) && chosen > 0 && chosen < rows.length) {
    picked = rows.filter((n) => n <= chosen)
  } else {
    return undefined
  }
  if (picked.length === 0 || picked.length === rows.length) return undefined
  return picked
}

function lyricsChoice(song) {
  const preferred = preferredLyrics(song)
  const shown = shownLyrics(song)
  return shown !== preferred ? shown : undefined
}

/** The slide choice sent when generating. Positions are omitted when every text box is kept. */
export function slideChoice(song, options = {}) {
  const choice = {}
  const lyrics = lyricsChoice(song)
  if (lyrics) choice.lyrics = lyrics
  const mark = options.mark
  const plan = shownPlan(song, mark)
  const picked = keepEstrofes(song, song?.showEstrofes, mark)
  if (plan && picked) {
    const slides = []
    for (const row of plan.rows) {
      if (picked.includes(row.n)) slides.push(...(row.slides || []))
    }
    if (slides.length) choice.slides = slides
  }
  if (options.sendTempo && song?.verseSeasons?.length) choice.season = song.showTempo || options.mark || 'comum'
  if (options.sendTempo && song?.verseSundays?.length) choice.sunday = song.showSunday || options.mark || song.verseSundays[0]
  return choice
}

/** The choice kept on this deck. The estrofes are numbers, not text-box positions. */
export function rememberedChoice(song) {
  const choice = {}
  const lyrics = lyricsChoice(song)
  if (lyrics) choice.lyrics = lyrics
  const picked = keepEstrofes(song, song?.showEstrofes)
  if (picked) choice.estrofes = picked
  if (song?.showTempo) choice.season = song.showTempo
  if (song?.showSunday) choice.sunday = song.showSunday
  return choice
}

export function withShow(song, previous) {
  const verses = song.verses || 0
  const versesAlt = song.versesAlt || 0
  let showLyrics = preferredLyrics(song)
  if (previous?.showLyrics === 'contentAlt' && versesAlt > 0) {
    showLyrics = 'contentAlt'
  } else if (previous?.showLyrics === 'content' && verses > 0) {
    showLyrics = 'content'
  }
  const next = { ...song, showLyrics }
  if (song.verseSeasons?.length && previous?.showTempo) next.showTempo = previous.showTempo
  if (song.verseSundays?.length && previous?.showSunday && song.verseSundays.includes(previous.showSunday)) {
    next.showSunday = previous.showSunday
  }
  const picked = keepEstrofes(next, previous?.showEstrofes)
  if (picked) next.showEstrofes = picked
  return next
}

const MASS_PREFIXES = ['RP', 'G', 'A', 'CR', 'S', 'P', 'C']

export function byBookId(a, b) {
  const left = massBookKey(a.bookId)
  const right = massBookKey(b.bookId)
  if (!left || !right) {
    if (!left && !right) {
      return byTitle(a, b)
    }
    return left ? -1 : 1
  }
  if (left.group !== right.group) {
    return left.group - right.group
  }
  if (left.prefixRank !== right.prefixRank) {
    return left.prefixRank - right.prefixRank
  }
  if (left.prefix !== right.prefix) {
    return left.prefix.localeCompare(right.prefix, 'pt', { sensitivity: 'base' })
  }
  if (left.n !== right.n) {
    return left.n - right.n
  }
  return byTitle(a, b)
}

function massBookKey(bookId) {
  const raw = (bookId || '').trim()
  if (!raw) {
    return null
  }
  const number = /^(\d+)$/.exec(raw)
  if (number) {
    return { group: 0, prefixRank: 0, prefix: '', n: Number(number[1]) }
  }
  const prefixed = /^([A-Za-z]+)(\d*)$/.exec(raw)
  if (!prefixed) {
    return { group: 1, prefixRank: MASS_PREFIXES.length, prefix: raw.toUpperCase(), n: -1 }
  }
  const prefix = prefixed[1].toUpperCase()
  const known = MASS_PREFIXES.indexOf(prefix)
  return {
    group: 1,
    prefixRank: known === -1 ? MASS_PREFIXES.length : known,
    prefix,
    n: prefixed[2] ? Number(prefixed[2]) : -1,
  }
}

function byTitle(a, b) {
  return (a.title || '').localeCompare(b.title || '', 'pt', { sensitivity: 'base' })
}

export function matches(song, query) {
  const needle = fold(query)
  if (!needle) {
    return true
  }
  return fold(song.title).includes(needle)
    || fold(song.titleAlt).includes(needle)
    || fold(song.bookId || '').includes(needle)
}

export function fold(value) {
  return (value || '')
    .toLowerCase()
    .normalize('NFD')
    .replace(/\p{M}/gu, '')
}

export const ETIQUETA_GROUPS = [
  { id: 'season', label: 'Tempo' },
  { id: 'moment', label: 'Momento' },
  { id: 'repertoire', label: 'Repertório' },
  { id: 'theme', label: 'Tema' },
]

/** How many etiquetas a row shows before the rest are asked for. */
export const TAG_PREVIEW = 3

const KIND_WORD = {
  season: 'Tempo',
  moment: 'Momento',
  repertoire: 'Repertório',
  theme: 'Tema',
}

export function etiquetaChip(kind, name) {
  const kindWord = KIND_WORD[kind] || ''
  return {
    kindWord,
    name,
    label: kindWord ? `${kindWord} · ${name}` : name,
  }
}

export function etiquetaLabel(kind, label) {
  return etiquetaChip(kind, label).label
}

export function hasEveryTempo(seasons) {
  const ids = seasons || []
  return TAG_SEASONS.every((season) => ids.includes(season.id))
}

/** The words a catalog row and the editor use. */
export function songEtiquetas(song) {
  const tags = []
  const seasons = song?.seasons || []
  if (hasEveryTempo(seasons)) {
    tags.push({ key: 'all-seasons', label: 'Todos os tempos', kind: 'all-seasons' })
  } else {
    for (const season of TAG_SEASONS) {
      if (seasons.includes(season.id)) {
        tags.push({
          key: `season-${season.id}`,
          kind: 'tempo',
          ...etiquetaChip('season', season.label),
        })
      }
    }
  }
  for (const moment of MOMENTS) {
    if ((song?.moments || []).includes(moment.id)) {
      tags.push({
        key: `moment-${moment.id}`,
        kind: 'momento',
        ...etiquetaChip('moment', moment.label),
      })
    }
  }
  for (const group of REPERTOIRE) {
    if ((song?.repertoire || []).includes(group.id)) {
      tags.push({
        key: `repertoire-${group.id}`,
        kind: 'repertorio',
        ...etiquetaChip('repertoire', group.label),
      })
    }
  }
  for (const theme of song?.themes || []) {
    const label = String(theme || '').trim()
    if (label) {
      tags.push({ key: `theme-${fold(label)}`, kind: 'tema', ...etiquetaChip('theme', label) })
    }
  }
  return tags
}

export function etiquetaFilterGroups(themes = []) {
  const groups = [
    {
      label: 'Momento',
      options: [
        ...MOMENTS.map((moment) => ({
          value: `moment:${moment.id}`,
          label: etiquetaLabel('moment', moment.label),
        })),
        { value: 'moment:none', label: 'Sem momento' },
      ],
    },
    {
      label: 'Tempo',
      options: [
        { value: 'season:all', label: 'Todos os tempos' },
        ...TAG_SEASONS.map((season) => ({
          value: `season:${season.id}`,
          label: etiquetaLabel('season', season.label),
        })),
      ],
    },
    {
      label: 'Repertório',
      options: REPERTOIRE.map((group) => ({
        value: `repertoire:${group.id}`,
        label: etiquetaLabel('repertoire', group.label),
      })),
    },
  ]
  const seen = new Map()
  for (const theme of themes) {
    const label = String(theme || '').trim()
    const id = fold(label)
    if (id && !seen.has(id)) seen.set(id, label)
  }
  if (seen.size) {
    groups.push({
      label: 'Tema',
      options: [...seen.values()].map((label) => ({
        value: `theme:${fold(label)}`,
        label: etiquetaLabel('theme', label),
      })),
    })
  }
  return groups
}

export function songMatchesEtiqueta(song, value) {
  if (!value) return true
  if (value === 'moment:none') return !(song.moments || []).length
  if (value.startsWith('moment:')) return (song.moments || []).includes(value.slice('moment:'.length))
  if (value === 'season:all') return hasEveryTempo(song.seasons)
  if (value.startsWith('season:')) return (song.seasons || []).includes(value.slice('season:'.length))
  if (value.startsWith('repertoire:')) return (song.repertoire || []).includes(value.slice('repertoire:'.length))
  if (value.startsWith('theme:')) {
    const id = value.slice('theme:'.length)
    return (song.themes || []).some((theme) => fold(theme) === id)
  }
  return true
}
