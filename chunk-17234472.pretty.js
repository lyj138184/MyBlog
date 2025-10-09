(window["webpackJsonp"] = window["webpackJsonp"] || []).push([
  ["chunk-17234472"],
  {
    "4ba5": function (t, s, a) {
      "use strict";
      a.r(s);
      a("14d9");
      var e = function () {
          var t = this,
            s = t._self._c;
          return s(
            "div",
            {
              staticStyle: { cursor: "pointer" },
              on: {
                click: function (s) {
                  return t.$router.push({ path: "/article/" + t.article.id });
                },
              },
            },
            [
              s("div", { staticClass: "space-post-image" }, [
                s(
                  "div",
                  { staticClass: "img-outer" },
                  [
                    s(
                      "el-image",
                      {
                        staticClass: "my-el-image img-inner",
                        attrs: {
                          lazy: "",
                          src: t.article.articleCover,
                          fit: "cover",
                        },
                      },
                      [
                        s(
                          "div",
                          {
                            staticClass: "image-slot",
                            attrs: { slot: "error" },
                            slot: "error",
                          },
                          [s("div", { staticClass: "error-space-image" })]
                        ),
                      ]
                    ),
                  ],
                  1
                ),
                t.article.hasVideo
                  ? s(
                      "div",
                      { staticClass: "hasVideo transformCenter" },
                      [s("svgEmoji", { attrs: { type: "16", size: 40 } })],
                      1
                    )
                  : t._e(),
                s("div", { staticClass: "post-meta" }, [
                  s(
                    "span",
                    [
                      s("svgEmoji", {
                        staticStyle: { "vertical-align": "-2px" },
                        attrs: { type: "9" },
                      }),
                      s("span", { staticClass: "post-num" }, [
                        t._v(t._s(t.article.viewCount)),
                      ]),
                    ],
                    1
                  ),
                  s(
                    "span",
                    { staticClass: "post-play" },
                    [
                      s("svgEmoji", {
                        staticStyle: { "vertical-align": "-2px" },
                        attrs: { type: "10" },
                      }),
                      s("span", { staticClass: "post-num" }, [
                        t._v(t._s(t.article.commentCount)),
                      ]),
                    ],
                    1
                  ),
                  t.$common.isEmpty(t.article.goodId) ||
                  t.$common.isEmpty(t.article.goodInfo)
                    ? t._e()
                    : s(
                        "span",
                        { staticClass: "post-play" },
                        [
                          s("svgEmoji", {
                            staticStyle: { "vertical-align": "-1px" },
                            attrs: { type: "11" },
                          }),
                          s("span", { staticClass: "post-num" }, [
                            t._v("￥" + t._s(t.article.goodInfo.price)),
                          ]),
                        ],
                        1
                      ),
                ]),
              ]),
              s("div", { staticClass: "space-post-title" }, [
                t._v(" " + t._s(t.article.articleTitle) + " "),
              ]),
              s("div", { staticClass: "space-post-info" }, [
                s(
                  "span",
                  [
                    s("svgEmoji", {
                      staticStyle: { "vertical-align": "-4px" },
                      attrs: { type: "33" },
                    }),
                  ],
                  1
                ),
                s("span", [t._v(t._s(t.article.username))]),
                s("span", [t._v("·")]),
                s("span", [
                  t._v(t._s(t.$common.getDateDiff(t.article.createTime))),
                ]),
              ]),
            ]
          );
        },
        i = [];
      const c = () => a.e("chunk-2d0ceb63").then(a.bind(null, "612d"));
      var o = {
          components: { svgEmoji: c },
          props: { article: { type: Object } },
          data() {
            return {};
          },
          computed: {},
          watch: {},
          created() {},
          mounted() {},
          methods: {},
        },
        r = o,
        l = (a("5ea1"), a("2877")),
        n = Object(l["a"])(r, e, i, !1, null, "67c9a1e6", null);
      s["default"] = n.exports;
    },
    "4e93": function (t, s, a) {},
    "5ea1": function (t, s, a) {
      "use strict";
      a("4e93");
    },
  },
]);
