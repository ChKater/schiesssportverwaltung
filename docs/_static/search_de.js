// The German translation of Sphinx has no text for the number of search results, and its plural rule returns
// a boolean instead of an index. Without this the search page stops with an error.
Documentation.addTranslations({
  locale: "de",
  messages: {
    "Search finished, found one page matching the search query.": [
      "Eine Seite gefunden.",
      "${resultCount} Seiten gefunden.",
    ],
  },
  plural_expr: "n === 1 ? 0 : 1",
});
