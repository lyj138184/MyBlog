import MarkdownIt from "markdown-it";
import markdownItAnchor from "markdown-it-anchor";
import hljs from "highlight.js";

let renderer: MarkdownIt | null = null;

export function getMarkdownRenderer(): MarkdownIt {
  if (renderer) {
    return renderer;
  }
  renderer = new MarkdownIt({
    html: true,
    linkify: true,
    typographer: true,
    highlight(code, lang) {
      if (lang && hljs.getLanguage(lang)) {
        return `<pre class="hljs"><code>${hljs.highlight(code, {
          language: lang,
          ignoreIllegals: true,
        }).value}</code></pre>`;
      }
      const escaped = MarkdownIt().utils.escapeHtml(code);
      return `<pre class="hljs"><code>${escaped}</code></pre>`;
    },
  }).use(markdownItAnchor, {
    slugify: (str: string) =>
      str
        .toLowerCase()
        .trim()
        .replace(/[^\w\u4e00-\u9fa5]+/g, "-")
        .replace(/^-+|-+$/g, ""),
  });
  return renderer;
}

export function renderMarkdown(source: string): string {
  return getMarkdownRenderer().render(source);
}
