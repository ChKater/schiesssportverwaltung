project = "Schießsportverwaltung"
author = "Christian Kater"
copyright = "Christian Kater"
language = "de"

extensions = ["myst_parser", "sphinx_external_toc"]
templates_path = ["_templates"]

# same behaviour as on GitHub: notice boxes and links to headings
myst_enable_extensions = ["alert"]
myst_heading_anchors = 3

html_theme = "shibuya"
html_title = project
html_baseurl = "https://chkater.github.io/schiesssportverwaltung/"
html_copy_source = False
html_static_path = ["_static"]
# has to be loaded after the translations of Sphinx
html_js_files = [("search_de.js", {"priority": 900})]
html_show_sourcelink = False
html_theme_options = {
    "accent_color": "green",
    "show_ai_links": False,
    "nav_links": [
        {"title": "GitHub", "url": "https://github.com/ChKater/schiesssportverwaltung"},
    ],
}
