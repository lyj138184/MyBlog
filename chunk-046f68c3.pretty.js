(window["webpackJsonp"] = window["webpackJsonp"] || []).push([
  ["chunk-046f68c3"],
  {
    "354b": function (t, e, i) {
      "use strict";
      i("f485");
    },
    7654: function (t, e, i) {
      "use strict";
      i.r(e);
      i("14d9");
      var s = function () {
          var t = this,
            e = t._self._c;
          return e(
            "div",
            [
              t._m(0),
              e(
                "div",
                {
                  staticClass:
                    "signature-wall myCenter my-animation-hideToShow",
                  style: t.indexHeight,
                },
                [
                  e(
                    "h1",
                    { staticClass: "playful" },
                    t._l(
                      t.$store.state.webInfo.webTitle.split(""),
                      function (i, s) {
                        return e("span", { key: s }, [t._v(t._s(i))]);
                      }
                    ),
                    0
                  ),
                  e(
                    "div",
                    {
                      staticClass: "printer",
                      on: {
                        click: function (e) {
                          return t.getGuShi();
                        },
                      },
                    },
                    [
                      e("printer", {
                        attrs: { printerInfo: t.printerInfo },
                        scopedSlots: t._u([
                          {
                            key: "paper",
                            fn: function (i) {
                              return [
                                e("h3", [
                                  t._v(" " + t._s(i.content)),
                                  e("span", { staticClass: "cursor" }, [
                                    t._v("|"),
                                  ]),
                                ]),
                              ];
                            },
                          },
                        ]),
                      }),
                    ],
                    1
                  ),
                  e("div", { attrs: { id: "bannerWave1" } }),
                  e("div", { attrs: { id: "bannerWave2" } }),
                  e("i", {
                    staticClass: "el-icon-arrow-down",
                    on: {
                      click: function (e) {
                        return t.navigation(".page-container-wrap");
                      },
                    },
                  }),
                ]
              ),
              e("div", { staticClass: "page-container-wrap" }, [
                e("div", { staticClass: "page-container" }, [
                  e(
                    "div",
                    { staticClass: "aside-content my-animation-hideToShow" },
                    [
                      e("myAside", {
                        attrs: {
                          publishData: t.publishData,
                          publishWeb: t.publishWeb,
                        },
                        on: {
                          changeSubFlag: t.changeSubFlag,
                          selectSort: t.selectSort,
                          selectArticle: t.selectArticle,
                        },
                      }),
                    ],
                    1
                  ),
                  e("div", { staticClass: "recent-posts" }, [
                    e(
                      "div",
                      {
                        staticClass:
                          "announcement background-opacity my-animation-hideToShow",
                      },
                      [
                        e("i", {
                          staticClass: "fa fa-volume-up",
                          attrs: { "aria-hidden": "true" },
                        }),
                        e(
                          "div",
                          t._l(t.$store.state.webInfo.notices, function (i, s) {
                            return e("div", { key: s }, [
                              t._v(" " + t._s(i) + " "),
                            ]);
                          }),
                          0
                        ),
                      ]
                    ),
                    e(
                      "div",
                      {
                        directives: [
                          {
                            name: "show",
                            rawName: "v-show",
                            value:
                              "1" === t.indexType &&
                              !t.$common.isEmpty(t.sortInfo) &&
                              !t.$common.isEmpty(t.sortArticles),
                            expression:
                              "indexType === '1' && !$common.isEmpty(sortInfo) && !$common.isEmpty(sortArticles)",
                          },
                        ],
                      },
                      t._l(t.sortInfo, function (i, s) {
                        return e("div", { key: s }, [
                          t.$common.isEmpty(t.sortArticles[i.id])
                            ? t._e()
                            : e(
                                "div",
                                [
                                  e(
                                    "div",
                                    {
                                      staticClass:
                                        "sort-article-first my-animation-hideToShow",
                                    },
                                    [
                                      e(
                                        "div",
                                        [
                                          e("svgEmoji", {
                                            staticStyle: {
                                              "vertical-align": "-4px",
                                            },
                                            attrs: { type: "12" },
                                          }),
                                          t._v(" " + t._s(i.sortName) + " "),
                                        ],
                                        1
                                      ),
                                      e(
                                        "div",
                                        {
                                          staticClass: "article-more",
                                          on: {
                                            click: function (e) {
                                              return t.$router.push({
                                                path: `/sort/${i.id}/0`,
                                              });
                                            },
                                          },
                                        },
                                        [
                                          e("svgEmoji", {
                                            attrs: { type: "19" },
                                          }),
                                          t._v(" MORE "),
                                        ],
                                        1
                                      ),
                                    ]
                                  ),
                                  e("sortArticle", {
                                    attrs: {
                                      articleList: t.sortArticles[i.id],
                                    },
                                  }),
                                ],
                                1
                              ),
                        ]);
                      }),
                      0
                    ),
                    e(
                      "div",
                      {
                        directives: [
                          {
                            name: "show",
                            rawName: "v-show",
                            value:
                              "3" === t.indexType &&
                              !t.$common.isEmpty(t.publishData),
                            expression:
                              "indexType === '3' && !$common.isEmpty(publishData)",
                          },
                        ],
                      },
                      t._l(t.publishData, function (i, s) {
                        return e(
                          "div",
                          { key: s },
                          [
                            e(
                              "div",
                              {
                                staticClass:
                                  "sort-article-first my-animation-hideToShow",
                              },
                              [
                                e(
                                  "div",
                                  [
                                    e("svgEmoji", {
                                      staticStyle: { "vertical-align": "-4px" },
                                      attrs: { type: "12" },
                                    }),
                                    t._v(" " + t._s(i.title) + " "),
                                  ],
                                  1
                                ),
                                e(
                                  "div",
                                  {
                                    staticClass: "article-more",
                                    on: {
                                      click: function (e) {
                                        return t.$common.jumpLink(i.url);
                                      },
                                    },
                                  },
                                  [
                                    e("svgEmoji", { attrs: { type: "19" } }),
                                    t._v(" MORE "),
                                  ],
                                  1
                                ),
                              ]
                            ),
                            e("sortArticle", {
                              attrs: {
                                realUrl: i.realUrl,
                                articleList: i.articles,
                              },
                            }),
                          ],
                          1
                        );
                      }),
                      0
                    ),
                    e(
                      "div",
                      {
                        directives: [
                          {
                            name: "show",
                            rawName: "v-show",
                            value:
                              "2" === t.indexType &&
                              !t.$common.isEmpty(t.articles),
                            expression:
                              "indexType === '2' && !$common.isEmpty(articles)",
                          },
                        ],
                      },
                      [
                        e("articleList", {
                          attrs: { articleList: t.articles },
                        }),
                        e("div", { staticClass: "pagination-wrap" }, [
                          t.pagination.total !== t.articles.length
                            ? e(
                                "div",
                                {
                                  staticClass: "pagination",
                                  on: {
                                    click: function (e) {
                                      return t.pageArticles();
                                    },
                                  },
                                },
                                [t._v(" 下一页 ")]
                              )
                            : e(
                                "div",
                                { staticStyle: { "user-select": "none" } },
                                [t._v(" ~~到底啦~~ ")]
                              ),
                        ]),
                      ],
                      1
                    ),
                  ]),
                ]),
              ]),
              e(
                "div",
                { staticStyle: { background: "var(--background)" } },
                [e("myFooter")],
                1
              ),
            ],
            1
          );
        },
        a = [
          function () {
            var t = this,
              e = t._self._c;
            return e(
              "el-image",
              {
                staticClass: "background-image-index",
                staticStyle: { animation: "header-effect 2s" },
                style: t.indexHeight,
                attrs: {
                  src: t.$common.isEmpty(t.$store.state.webInfo.backgroundImage)
                    ? t.$store.state.webInfo.randomCover[
                        Math.floor(
                          Math.random() *
                            t.$store.state.webInfo.randomCover.length
                        )
                      ]
                    : t.$store.state.webInfo.backgroundImage,
                  fit: "cover",
                },
              },
              [
                e("div", {
                  staticClass: "image-slot background-image-index-error",
                  style: t.indexHeight,
                  attrs: { slot: "error" },
                  slot: "error",
                }),
              ]
            );
          },
        ];
      i("e9f5"), i("7d54"), i("88a7"), i("271a"), i("5494");
      const n = () => i.e("chunk-2d0e1459").then(i.bind(null, "7a70")),
        r = () => i.e("chunk-f9b9cb56").then(i.bind(null, "b263")),
        o = () => i.e("chunk-e564e8d8").then(i.bind(null, "5321")),
        c = () => i.e("chunk-7c2fa3c2").then(i.bind(null, "68e4")),
        l = () => i.e("chunk-3a5d62b1").then(i.bind(null, "97b4")),
        h = () => i.e("chunk-2d0ceb63").then(i.bind(null, "612d"));
      var u = {
          components: {
            printer: n,
            articleList: r,
            sortArticle: o,
            myFooter: c,
            myAside: l,
            svgEmoji: h,
          },
          data() {
            return {
              indexHeight: {
                height:
                  (this.$store.state.sysConfig["web.index.height"] || "50") +
                  "vh",
              },
              indexType: this.$store.state.sysConfig["web.blog"] || "1",
              printerInfo: this.$store.state.sysConfig["web.blog.yiyan"] || "",
              pagination: {
                current: 1,
                size: 10,
                total: 0,
                searchKey: "",
                sortId: null,
                articleSearch: "",
              },
              guShi: { content: "", origin: "", author: "", category: "" },
              articles: [],
              sortArticles: {},
              publishWeb: null,
              publishData: null,
            };
          },
          watch: {},
          async created() {
            this.$common.isEmpty(this.printerInfo) && this.getGuShi(),
              this.getPublishWeb(),
              "1" === this.indexType
                ? await this.getSortArticles()
                : "2" === this.indexType && (await this.getArticles());
          },
          computed: {
            sortInfo() {
              return this.$store.getters.navigationBar;
            },
          },
          mounted() {
            this.$help.helpMessage(this, "blog");
          },
          methods: {
            async selectSort(t) {
              (this.pagination = {
                current: 1,
                size: 10,
                total: 0,
                searchKey: "",
                sortId: t.id,
                articleSearch: "",
              }),
                await this.getArticles(!0),
                this.$nextTick(() => {
                  (this.indexType = "2"),
                    $(".announcement").css("max-width", "780px"),
                    document
                      .querySelector(".recent-posts")
                      .scrollIntoView({
                        behavior: "smooth",
                        block: "start",
                        inline: "nearest",
                      });
                });
            },
            async selectArticle(t) {
              (this.pagination = {
                current: 1,
                size: 10,
                total: 0,
                searchKey: "",
                sortId: null,
                articleSearch: t,
              }),
                await this.getArticles(!0),
                this.$nextTick(() => {
                  (this.indexType = "2"),
                    $(".announcement").css("max-width", "780px"),
                    document
                      .querySelector(".recent-posts")
                      .scrollIntoView({
                        behavior: "smooth",
                        block: "start",
                        inline: "nearest",
                      });
                });
            },
            pageArticles() {
              (this.pagination.current = this.pagination.current + 1),
                this.getArticles();
            },
            changeSubFlag() {
              "3" !== this.indexType
                ? ((this.indexType = "3"), this.getPublishData())
                : (this.indexType =
                    this.$store.state.sysConfig["web.blog"] || "1");
            },
            getPublishWeb() {
              null === this.publishWeb &&
                this.$http
                  .get(
                    this.$constant.baseURL +
                      "/webInfo/getPublishWeb?isPublish=true"
                  )
                  .then((t) => {
                    (this.publishWeb = []),
                      this.$common.isEmpty(t.data) ||
                        (this.publishWeb = t.data);
                  })
                  .catch((t) => {
                    this.$message({ message: t.message, type: "error" });
                  });
            },
            getPublishData() {
              null === this.publishData &&
                ((this.publishData = []),
                this.$common.isEmpty(this.publishWeb) ||
                  this.publishWeb.forEach((t) => {
                    try {
                      let e = new URL(t.url),
                        i = e.protocol.replace(":", ""),
                        s = e.hostname,
                        a = `${i}://${s}`;
                      this.$http
                        .get(a + "/api/webInfo/getSubscribeArticle")
                        .then((e) => {
                          this.$common.isEmpty(e.data) ||
                            ((t.articles = e.data),
                            (t.realUrl = a),
                            this.publishData.push(t));
                        })
                        .catch((t) => {});
                    } catch (e) {}
                  }));
            },
            async getArticles(t) {
              await this.$http
                .post(
                  this.$constant.baseURL + "/article/listArticle",
                  this.pagination
                )
                .then((e) => {
                  t && (this.articles = []),
                    this.$common.isEmpty(e.data) ||
                      ((this.articles = this.articles.concat(e.data.records)),
                      (this.pagination.total = e.data.total));
                })
                .catch((t) => {
                  this.$message({ message: t.message, type: "error" });
                });
            },
            async getSortArticles() {
              await this.$http
                .get(this.$constant.baseURL + "/article/listSortArticle")
                .then((t) => {
                  this.$common.isEmpty(t.data) || (this.sortArticles = t.data);
                })
                .catch((t) => {
                  this.$message({ message: t.message, type: "error" });
                });
            },
            navigation(t) {
              let e = document.querySelector(t);
              window.scrollTo({ top: e.offsetTop, behavior: "smooth" });
            },
            getGuShi() {
              let t = this,
                e = new XMLHttpRequest();
              e.open("get", this.$constant.jinrishici),
                (e.onreadystatechange = function () {
                  4 === e.readyState &&
                    ((t.guShi = JSON.parse(e.responseText)),
                    (t.printerInfo = t.guShi.content));
                }),
                e.send();
            },
          },
        },
        d = u,
        p = (i("354b"), i("2877")),
        m = Object(p["a"])(d, s, a, !1, null, "466e89d8", null);
      e["default"] = m.exports;
    },
    "7d54": function (t, e, i) {
      "use strict";
      var s = i("23e7"),
        a = i("2266"),
        n = i("59ed"),
        r = i("825a"),
        o = i("46c4");
      s(
        { target: "Iterator", proto: !0, real: !0 },
        {
          forEach: function (t) {
            r(this), n(t);
            var e = o(this),
              i = 0;
            a(
              e,
              function (e) {
                t(e, i++);
              },
              { IS_RECORD: !0 }
            );
          },
        }
      );
    },
    f485: function (t, e, i) {},
  },
]);
