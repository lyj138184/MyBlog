(window["webpackJsonp"] = window["webpackJsonp"] || []).push([
  ["chunk-3a5d62b1"],
  {
    "515a": function (t, e, i) {
      "use strict";
      i("f51a");
    },
    "97b4": function (t, e, i) {
      "use strict";
      i.r(e);
      i("14d9");
      var s = function () {
          var t = this,
            e = t._self._c;
          return e("div", [
            e("div", { staticClass: "myAside-container" }, [
              t.$common.mobile()
                ? t._e()
                : e(
                    "div",
                    {
                      staticClass:
                        "card-content1 shadow-box background-opacity",
                    },
                    [
                      e("el-avatar", {
                        staticClass: "user-avatar",
                        staticStyle: { "margin-top": "20px" },
                        attrs: { size: 120, src: t.webInfo.avatar },
                      }),
                      e("div", { staticClass: "web-name" }, [
                        t._v(t._s(t.webInfo.webName)),
                      ]),
                      e("div", { staticClass: "web-info" }, [
                        e("div", { staticClass: "blog-info-box" }, [
                          e("span", [t._v("文章")]),
                          e("span", { staticClass: "blog-info-num" }, [
                            t._v(t._s(t.$store.getters.articleTotal)),
                          ]),
                        ]),
                        e("div", { staticClass: "blog-info-box" }, [
                          e("span", [t._v("分类")]),
                          e("span", { staticClass: "blog-info-num" }, [
                            t._v(t._s(t.$store.state.sortInfo.length)),
                          ]),
                        ]),
                        e("div", { staticClass: "blog-info-box" }, [
                          e("span", [t._v("访问量")]),
                          e("span", { staticClass: "blog-info-num" }, [
                            t._v(t._s(t.webInfo.historyAllCount)),
                          ]),
                        ]),
                      ]),
                      e(
                        "a",
                        {
                          staticClass: "collection-btn",
                          on: {
                            click: function (e) {
                              return t.showTip();
                            },
                          },
                        },
                        [
                          e("i", {
                            staticClass: "el-icon-star-off",
                            staticStyle: { "margin-right": "2px" },
                          }),
                          t._v("朋友圈 "),
                        ]
                      ),
                    ],
                    1
                  ),
              t.$common.mobile()
                ? t._e()
                : e(
                    "div",
                    {
                      staticClass: "shadow-box background-opacity wow",
                      staticStyle: { padding: "15px", "border-radius": "10px" },
                    },
                    [
                      e(
                        "div",
                        {
                          staticStyle: {
                            color: "var(--lightGreen)",
                            "font-size": "20px",
                            "font-weight": "bold",
                            "margin-bottom": "10px",
                          },
                        },
                        [t._v(" 搜索 ")]
                      ),
                      e("div", { staticStyle: { display: "flex" } }, [
                        e("input", {
                          directives: [
                            {
                              name: "model",
                              rawName: "v-model",
                              value: t.articleSearch,
                              expression: "articleSearch",
                            },
                          ],
                          staticClass: "ais-SearchBox-input",
                          attrs: {
                            type: "text",
                            placeholder: "搜索文章",
                            maxlength: "32",
                          },
                          domProps: { value: t.articleSearch },
                          on: {
                            input: function (e) {
                              e.target.composing ||
                                (t.articleSearch = e.target.value);
                            },
                          },
                        }),
                        e(
                          "div",
                          {
                            staticClass: "ais-SearchBox-submit",
                            on: {
                              click: function (e) {
                                return t.selectArticle();
                              },
                            },
                          },
                          [
                            e("svgEmoji", {
                              staticStyle: {
                                "vertical-align": "-5px",
                                "margin-left": "18px",
                              },
                              attrs: { type: "15", size: 20 },
                            }),
                          ],
                          1
                        ),
                      ]),
                    ]
                  ),
              t.$common.isEmpty(t.publishWeb)
                ? t._e()
                : e(
                    "div",
                    {
                      staticClass: "shadow-box background-opacity wow",
                      staticStyle: {
                        position: "relative",
                        color: "var(--maxLightRed)",
                        padding: "25px",
                        "border-radius": "10px",
                        cursor: "pointer",
                        "font-weight": "bold",
                        "font-size": "18px",
                      },
                      on: {
                        click: function (e) {
                          return t.changeSubFlag();
                        },
                      },
                    },
                    [
                      e("span", [t._v("💯友站")]),
                      e(
                        "span",
                        { staticClass: "sub-button-car" },
                        [e("svgEmoji", { attrs: { type: "2", size: 40 } })],
                        1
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
                        !t.$common.isEmpty(t.recommends) &&
                        (!t.$common.mobile() || !0 === t.recommendArticlesFlag),
                      expression:
                        "!$common.isEmpty(recommends) && (!$common.mobile() || recommendArticlesFlag === true)",
                    },
                  ],
                  staticClass: "shadow-box background-opacity wow",
                  staticStyle: {
                    padding: "25px 15px 15px",
                    "border-radius": "10px",
                  },
                },
                [
                  t._m(0),
                  t._l(t.recommends, function (i, s) {
                    return e("div", { key: s }, [
                      e(
                        "div",
                        [
                          e("videoPlayer", {
                            attrs: {
                              url: {
                                src: t.$common.isEmpty(i.url) ? i.cover : i.url,
                              },
                              size: "mini",
                              cover: t.$common.isEmpty(i.cover)
                                ? t.$store.state.webInfo.backgroundImage
                                : i.cover,
                            },
                          }),
                        ],
                        1
                      ),
                      e(
                        "div",
                        {
                          staticClass: "aside-recommend-title",
                          on: {
                            click: function (e) {
                              return t.$common.jumpLink(i.introduction);
                            },
                          },
                        },
                        [t._v(" " + t._s(i.title) + " ")]
                      ),
                    ]);
                  }),
                ],
                2
              ),
              e(
                "div",
                {
                  directives: [
                    {
                      name: "show",
                      rawName: "v-show",
                      value:
                        !t.$common.isEmpty(t.recommendArticles) &&
                        (!t.$common.mobile() || !0 === t.recommendArticlesFlag),
                      expression:
                        "!$common.isEmpty(recommendArticles) && (!$common.mobile() || recommendArticlesFlag === true)",
                    },
                  ],
                  staticClass: "shadow-box background-opacity wow",
                  staticStyle: { padding: "25px", "border-radius": "10px" },
                },
                [
                  t._m(1),
                  t._l(t.recommendArticles, function (i, s) {
                    return e(
                      "div",
                      {
                        key: s,
                        on: {
                          click: function (e) {
                            return t.$router.push({ path: "/article/" + i.id });
                          },
                        },
                      },
                      [
                        e("div", { staticClass: "aside-post-detail" }, [
                          e("div", { staticClass: "aside-post-image" }, [
                            e(
                              "div",
                              { staticClass: "img-outer" },
                              [
                                e(
                                  "el-image",
                                  {
                                    staticClass: "my-el-image img-inner",
                                    attrs: {
                                      lazy: "",
                                      src: i.articleCover,
                                      fit: "cover",
                                    },
                                  },
                                  [
                                    e(
                                      "div",
                                      {
                                        staticClass: "image-slot",
                                        attrs: { slot: "error" },
                                        slot: "error",
                                      },
                                      [
                                        e("div", {
                                          staticClass: "error-aside-image",
                                        }),
                                      ]
                                    ),
                                  ]
                                ),
                              ],
                              1
                            ),
                            i.hasVideo
                              ? e(
                                  "div",
                                  { staticClass: "hasVideo transformCenter" },
                                  [
                                    e("svgEmoji", {
                                      attrs: { type: "16", size: 30 },
                                    }),
                                  ],
                                  1
                                )
                              : t._e(),
                          ]),
                          e("div", { staticClass: "aside-post-title" }, [
                            t._v(" " + t._s(i.articleTitle) + " "),
                          ]),
                        ]),
                        e("div", { staticClass: "aside-post-date" }, [
                          e("i", {
                            staticClass: "el-icon-date",
                            staticStyle: { color: "var(--greyFont)" },
                          }),
                          t._v(t._s(i.createTime) + " "),
                        ]),
                      ]
                    );
                  }),
                ],
                2
              ),
              t.$common.mobile()
                ? t._e()
                : e(
                    "div",
                    { staticClass: "selectSort" },
                    t._l(t.sortInfo, function (i, s) {
                      return e(
                        "div",
                        {
                          key: s,
                          staticClass: "shadow-box-mini background-opacity wow",
                          staticStyle: {
                            position: "relative",
                            padding: "10px 25px 15px",
                            "border-radius": "10px",
                            cursor: "pointer",
                            color: "var(--white)",
                          },
                          style: {
                            background:
                              t.$constant.sortColor[
                                s % t.$constant.sortColor.length
                              ],
                          },
                          on: {
                            click: function (e) {
                              return t.selectSort(i);
                            },
                          },
                        },
                        [
                          e("div", [t._v("速览")]),
                          e("div", { staticClass: "sort-name" }, [
                            t._v(" " + t._s(i.sortName) + " "),
                          ]),
                          e(
                            "div",
                            {
                              staticStyle: {
                                "font-weight": "bold",
                                "margin-top": "15px",
                                "white-space": "nowrap",
                                "text-overflow": "ellipsis",
                                overflow: "hidden",
                              },
                            },
                            [t._v(" " + t._s(i.sortDescription) + " ")]
                          ),
                        ]
                      );
                    }),
                    0
                  ),
              t._e(),
              t.$common.isEmpty(t.messageList) || t.$common.mobile()
                ? t._e()
                : e(
                    "div",
                    {
                      staticClass:
                        "shadow-box-mini background-opacity wow admire-box",
                    },
                    [
                      e(
                        "div",
                        {
                          staticStyle: {
                            "font-weight": "bold",
                            "margin-bottom": "20px",
                          },
                        },
                        [t._v("📌最新树洞")]
                      ),
                      e(
                        "div",
                        [
                          e(
                            "vue-seamless-scroll",
                            {
                              staticStyle: {
                                height: "300px",
                                overflow: "hidden",
                              },
                              attrs: { data: t.messageList },
                            },
                            t._l(t.messageList, function (i, s) {
                              return e("div", { key: s }, [
                                e(
                                  "div",
                                  { staticStyle: { display: "flex" } },
                                  [
                                    e("el-avatar", {
                                      staticStyle: { "margin-bottom": "10px" },
                                      attrs: { size: 36, src: i.avatar },
                                    }),
                                    e(
                                      "div",
                                      {
                                        staticStyle: {
                                          "margin-left": "10px",
                                          height: "36px",
                                          "line-height": "36px",
                                          overflow: "hidden",
                                          width: "calc(100% - 46px)",
                                        },
                                      },
                                      [t._v(" " + t._s(i.message) + " ")]
                                    ),
                                  ],
                                  1
                                ),
                              ]);
                            }),
                            0
                          ),
                        ],
                        1
                      ),
                    ]
                  ),
            ]),
          ]);
        },
        o = [
          function () {
            var t = this,
              e = t._self._c;
            return e(
              "div",
              {
                staticStyle: {
                  color: "var(--lightGreen)",
                  "font-weight": "bold",
                  "font-size": "18px",
                  "margin-bottom": "15px",
                },
              },
              [e("span", [t._v("🍃推荐位")])]
            );
          },
          function () {
            var t = this,
              e = t._self._c;
            return e("div", { staticClass: "card-content2-title" }, [
              e("span", [t._v("🥝推荐文章")]),
            ]);
          },
          function () {
            var t = this,
              e = t._self._c;
            return e("div", { staticClass: "card-content2-title" }, [
              e("i", {
                staticClass: "el-icon-folder-opened card-content2-icon",
              }),
              e("span", [t._v("分类")]),
            ]);
          },
        ],
        n = i("a939"),
        a = i.n(n);
      const r = () => i.e("chunk-a63d92b2").then(i.bind(null, "fca0")),
        c = () => i.e("chunk-2d0ceb63").then(i.bind(null, "612d"));
      var l = {
          components: { vueSeamlessScroll: a.a, videoPlayer: r, svgEmoji: c },
          props: {
            publishWeb: {
              type: Array,
              default: function () {
                return [];
              },
            },
            publishData: {
              type: Array,
              default: function () {
                return [];
              },
            },
          },
          data() {
            return {
              pagination: { current: 1, size: 5, recommendStatus: !0 },
              recommendArticlesFlag: !0,
              recommendArticles: [],
              articleSearch: "",
              messageList: [],
              recommends: [],
            };
          },
          computed: {
            webInfo() {
              return this.$store.state.webInfo;
            },
            sortInfo() {
              return this.$store.getters.navigationBar;
            },
          },
          created() {
            this.getRecommendArticles(),
              this.listRecommend(),
              "true" === this.$store.state.sysConfig["web.index.message"] &&
                this.listNewTreeHole();
          },
          methods: {
            listRecommend() {
              this.$http
                .post(this.$constant.baseURL + "/webInfo/listRecommend", {
                  current: 1,
                  size: 9999,
                })
                .then((t) => {
                  this.$common.isEmpty(t.data) ||
                    this.$common.isEmpty(t.data.records) ||
                    (this.recommends = t.data.records);
                })
                .catch((t) => {
                  this.$message({ message: t.message, type: "error" });
                });
            },
            selectSort(t) {
              this.$emit("selectSort", t);
            },
            changeSubFlag() {
              (this.recommendArticlesFlag = !this.recommendArticlesFlag),
                this.$emit("changeSubFlag");
            },
            selectArticle() {
              this.$emit("selectArticle", this.articleSearch);
            },
            listNewTreeHole() {
              this.$http
                .get(this.$constant.baseURL + "/webInfo/listNewTreeHole")
                .then((t) => {
                  this.$common.isEmpty(t.data) || (this.messageList = t.data);
                })
                .catch((t) => {
                  this.$message({ message: t.message, type: "error" });
                });
            },
            getRecommendArticles() {
              this.$http
                .post(
                  this.$constant.baseURL + "/article/listArticle",
                  this.pagination
                )
                .then((t) => {
                  this.$common.isEmpty(t.data) ||
                    (this.recommendArticles = t.data.records);
                })
                .catch((t) => {
                  this.$message({ message: t.message, type: "error" });
                });
            },
            showTip() {
              this.$router.push({ path: "/weiYan" });
            },
          },
        },
        h = l,
        u = (i("515a"), i("2877")),
        d = Object(u["a"])(h, s, o, !1, null, "6adcd738", null);
      e["default"] = d.exports;
    },
    a939: function (t, e, i) {
      !(function (e, i) {
        t.exports = i();
      })("undefined" != typeof self && self, function () {
        return (function (t) {
          function e(s) {
            if (i[s]) return i[s].exports;
            var o = (i[s] = { i: s, l: !1, exports: {} });
            return t[s].call(o.exports, o, o.exports, e), (o.l = !0), o.exports;
          }
          var i = {};
          return (
            (e.m = t),
            (e.c = i),
            (e.d = function (t, i, s) {
              e.o(t, i) ||
                Object.defineProperty(t, i, {
                  configurable: !1,
                  enumerable: !0,
                  get: s,
                });
            }),
            (e.n = function (t) {
              var i =
                t && t.__esModule
                  ? function () {
                      return t.default;
                    }
                  : function () {
                      return t;
                    };
              return e.d(i, "a", i), i;
            }),
            (e.o = function (t, e) {
              return Object.prototype.hasOwnProperty.call(t, e);
            }),
            (e.p = ""),
            e((e.s = 1))
          );
        })([
          function (t, e, i) {
            "use strict";
            Object.defineProperty(e, "__esModule", { value: !0 }), i(4)();
            var s = i(5),
              o = i(6);
            e.default = {
              name: "vue-seamless-scroll",
              data: function () {
                return {
                  xPos: 0,
                  yPos: 0,
                  delay: 0,
                  copyHtml: "",
                  height: 0,
                  width: 0,
                  realBoxWidth: 0,
                };
              },
              props: {
                data: {
                  type: Array,
                  default: function () {
                    return [];
                  },
                },
                classOption: {
                  type: Object,
                  default: function () {
                    return {};
                  },
                },
              },
              computed: {
                leftSwitchState: function () {
                  return this.xPos < 0;
                },
                rightSwitchState: function () {
                  return Math.abs(this.xPos) < this.realBoxWidth - this.width;
                },
                leftSwitchClass: function () {
                  return this.leftSwitchState
                    ? ""
                    : this.options.switchDisabledClass;
                },
                rightSwitchClass: function () {
                  return this.rightSwitchState
                    ? ""
                    : this.options.switchDisabledClass;
                },
                leftSwitch: function () {
                  return {
                    position: "absolute",
                    margin:
                      this.height / 2 +
                      "px 0 0 -" +
                      this.options.switchOffset +
                      "px",
                    transform: "translate(-100%,-50%)",
                  };
                },
                rightSwitch: function () {
                  return {
                    position: "absolute",
                    margin:
                      this.height / 2 +
                      "px 0 0 " +
                      (this.width + this.options.switchOffset) +
                      "px",
                    transform: "translateY(-50%)",
                  };
                },
                float: function () {
                  return this.isHorizontal
                    ? { float: "left", overflow: "hidden" }
                    : { overflow: "hidden" };
                },
                pos: function () {
                  return {
                    transform:
                      "translate(" + this.xPos + "px," + this.yPos + "px)",
                    transition: "all " + this.ease + " " + this.delay + "ms",
                    overflow: "hidden",
                  };
                },
                defaultOption: function () {
                  return {
                    step: 1,
                    limitMoveNum: 5,
                    hoverStop: !0,
                    direction: 1,
                    openTouch: !0,
                    singleHeight: 0,
                    singleWidth: 0,
                    waitTime: 1e3,
                    switchOffset: 30,
                    autoPlay: !0,
                    navigation: !1,
                    switchSingleStep: 134,
                    switchDelay: 400,
                    switchDisabledClass: "disabled",
                    isSingleRemUnit: !1,
                  };
                },
                options: function () {
                  return o({}, this.defaultOption, this.classOption);
                },
                navigation: function () {
                  return this.options.navigation;
                },
                autoPlay: function () {
                  return !this.navigation && this.options.autoPlay;
                },
                scrollSwitch: function () {
                  return this.data.length >= this.options.limitMoveNum;
                },
                hoverStopSwitch: function () {
                  return (
                    this.options.hoverStop && this.autoPlay && this.scrollSwitch
                  );
                },
                canTouchScroll: function () {
                  return this.options.openTouch;
                },
                isHorizontal: function () {
                  return this.options.direction > 1;
                },
                baseFontSize: function () {
                  return this.options.isSingleRemUnit
                    ? parseInt(
                        window.getComputedStyle(document.documentElement, null)
                          .fontSize
                      )
                    : 1;
                },
                realSingleStopWidth: function () {
                  return this.options.singleWidth * this.baseFontSize;
                },
                realSingleStopHeight: function () {
                  return this.options.singleHeight * this.baseFontSize;
                },
                step: function () {
                  var t = this.options.step;
                  return (
                    this.isHorizontal
                      ? this.realSingleStopWidth
                      : this.realSingleStopHeight,
                    t
                  );
                },
              },
              methods: {
                reset: function () {
                  this._cancle(), this._initMove();
                },
                leftSwitchClick: function () {
                  if (this.leftSwitchState)
                    return Math.abs(this.xPos) < this.options.switchSingleStep
                      ? void (this.xPos = 0)
                      : void (this.xPos += this.options.switchSingleStep);
                },
                rightSwitchClick: function () {
                  if (this.rightSwitchState)
                    return this.realBoxWidth - this.width + this.xPos <
                      this.options.switchSingleStep
                      ? void (this.xPos = this.width - this.realBoxWidth)
                      : void (this.xPos -= this.options.switchSingleStep);
                },
                _cancle: function () {
                  cancelAnimationFrame(this.reqFrame || "");
                },
                touchStart: function (t) {
                  var e = this;
                  if (this.canTouchScroll) {
                    var i = void 0,
                      s = t.targetTouches[0],
                      o = this.options,
                      n = o.waitTime,
                      a = o.singleHeight,
                      r = o.singleWidth;
                    (this.startPos = { x: s.pageX, y: s.pageY }),
                      (this.startPosY = this.yPos),
                      (this.startPosX = this.xPos),
                      a && r
                        ? (i && clearTimeout(i),
                          (i = setTimeout(function () {
                            e._cancle();
                          }, n + 20)))
                        : this._cancle();
                  }
                },
                touchMove: function (t) {
                  if (
                    !(
                      !this.canTouchScroll ||
                      t.targetTouches.length > 1 ||
                      (t.scale && 1 !== t.scale)
                    )
                  ) {
                    var e = t.targetTouches[0],
                      i = this.options.direction;
                    (this.endPos = {
                      x: e.pageX - this.startPos.x,
                      y: e.pageY - this.startPos.y,
                    }),
                      event.preventDefault();
                    var s =
                      Math.abs(this.endPos.x) < Math.abs(this.endPos.y) ? 1 : 0;
                    1 === s && i < 2
                      ? (this.yPos = this.startPosY + this.endPos.y)
                      : 0 === s &&
                        i > 1 &&
                        (this.xPos = this.startPosX + this.endPos.x);
                  }
                },
                touchEnd: function () {
                  var t = this;
                  if (this.canTouchScroll) {
                    var e = void 0,
                      i = this.options.direction;
                    if (((this.delay = 50), 1 === i))
                      this.yPos > 0 && (this.yPos = 0);
                    else if (0 === i) {
                      var s = (this.realBoxHeight / 2) * -1;
                      this.yPos < s && (this.yPos = s);
                    } else if (2 === i) this.xPos > 0 && (this.xPos = 0);
                    else if (3 === i) {
                      var o = -1 * this.realBoxWidth;
                      this.xPos < o && (this.xPos = o);
                    }
                    e && clearTimeout(e),
                      (e = setTimeout(function () {
                        (t.delay = 0), t._move();
                      }, this.delay));
                  }
                },
                enter: function () {
                  this.hoverStopSwitch && this._stopMove();
                },
                leave: function () {
                  this.hoverStopSwitch && this._startMove();
                },
                _move: function () {
                  this.isHover ||
                    (this._cancle(),
                    (this.reqFrame = requestAnimationFrame(
                      function () {
                        var t = this,
                          e = this.realBoxHeight / 2,
                          i = this.realBoxWidth / 2,
                          s = this.options,
                          o = s.direction,
                          n = s.waitTime,
                          a = this.step;
                        1 === o
                          ? (Math.abs(this.yPos) >= e &&
                              (this.$emit("ScrollEnd"), (this.yPos = 0)),
                            (this.yPos -= a))
                          : 0 === o
                          ? (this.yPos >= 0 &&
                              (this.$emit("ScrollEnd"), (this.yPos = -1 * e)),
                            (this.yPos += a))
                          : 2 === o
                          ? (Math.abs(this.xPos) >= i &&
                              (this.$emit("ScrollEnd"), (this.xPos = 0)),
                            (this.xPos -= a))
                          : 3 === o &&
                            (this.xPos >= 0 &&
                              (this.$emit("ScrollEnd"), (this.xPos = -1 * i)),
                            (this.xPos += a)),
                          this.singleWaitTime &&
                            clearTimeout(this.singleWaitTime),
                          this.realSingleStopHeight
                            ? Math.abs(this.yPos) % this.realSingleStopHeight <
                              a
                              ? (this.singleWaitTime = setTimeout(function () {
                                  t._move();
                                }, n))
                              : this._move()
                            : this.realSingleStopWidth &&
                              Math.abs(this.xPos) % this.realSingleStopWidth < a
                            ? (this.singleWaitTime = setTimeout(function () {
                                t._move();
                              }, n))
                            : this._move();
                      }.bind(this)
                    )));
                },
                _initMove: function () {
                  var t = this;
                  this.$nextTick(function () {
                    var e = t.options.switchDelay,
                      i = t.autoPlay,
                      s = t.isHorizontal;
                    if ((t._dataWarm(t.data), (t.copyHtml = ""), s)) {
                      (t.height = t.$refs.wrap.offsetHeight),
                        (t.width = t.$refs.wrap.offsetWidth);
                      var o = t.$refs.slotList.offsetWidth;
                      i && (o = 2 * o + 1),
                        (t.$refs.realBox.style.width = o + "px"),
                        (t.realBoxWidth = o);
                    }
                    if (!i) return (t.ease = "linear"), void (t.delay = e);
                    (t.ease = "ease-in"),
                      (t.delay = 0),
                      t.scrollSwitch
                        ? ((t.copyHtml = t.$refs.slotList.innerHTML),
                          setTimeout(function () {
                            (t.realBoxHeight = t.$refs.realBox.offsetHeight),
                              t._move();
                          }, 0))
                        : (t._cancle(), (t.yPos = t.xPos = 0));
                  });
                },
                _dataWarm: function (t) {
                  t.length;
                },
                _startMove: function () {
                  (this.isHover = !1), this._move();
                },
                _stopMove: function () {
                  (this.isHover = !0),
                    this.singleWaitTime && clearTimeout(this.singleWaitTime),
                    this._cancle();
                },
              },
              mounted: function () {
                this._initMove();
              },
              watch: {
                data: function (t, e) {
                  this._dataWarm(t), s(t, e) || this.reset();
                },
                autoPlay: function (t) {
                  t ? this.reset() : this._stopMove();
                },
              },
              beforeCreate: function () {
                (this.reqFrame = null),
                  (this.singleWaitTime = null),
                  (this.isHover = !1),
                  (this.ease = "ease-in");
              },
              beforeDestroy: function () {
                this._cancle(), clearTimeout(this.singleWaitTime);
              },
            };
          },
          function (t, e, i) {
            "use strict";
            Object.defineProperty(e, "__esModule", { value: !0 });
            var s = i(2),
              o = (function (t) {
                return t && t.__esModule ? t : { default: t };
              })(s);
            (o.default.install = function (t) {
              var e =
                arguments.length > 1 && void 0 !== arguments[1]
                  ? arguments[1]
                  : {};
              t.component(e.componentName || o.default.name, o.default);
            }),
              "undefined" != typeof window &&
                window.Vue &&
                Vue.component(o.default.name, o.default),
              (e.default = o.default);
          },
          function (t, e, i) {
            "use strict";
            Object.defineProperty(e, "__esModule", { value: !0 });
            var s = i(0),
              o = i.n(s);
            for (var n in s)
              "default" !== n &&
                (function (t) {
                  i.d(e, t, function () {
                    return s[t];
                  });
                })(n);
            var a = i(7),
              r = i(3),
              c = r(o.a, a.a, !1, null, null, null);
            e.default = c.exports;
          },
          function (t, e) {
            t.exports = function (t, e, i, s, o, n) {
              var a,
                r = (t = t || {}),
                c = typeof t.default;
              ("object" !== c && "function" !== c) ||
                ((a = t), (r = t.default));
              var l,
                h = "function" == typeof r ? r.options : r;
              if (
                (e &&
                  ((h.render = e.render),
                  (h.staticRenderFns = e.staticRenderFns),
                  (h._compiled = !0)),
                i && (h.functional = !0),
                o && (h._scopeId = o),
                n
                  ? ((l = function (t) {
                      (t =
                        t ||
                        (this.$vnode && this.$vnode.ssrContext) ||
                        (this.parent &&
                          this.parent.$vnode &&
                          this.parent.$vnode.ssrContext)),
                        t ||
                          "undefined" == typeof __VUE_SSR_CONTEXT__ ||
                          (t = __VUE_SSR_CONTEXT__),
                        s && s.call(this, t),
                        t &&
                          t._registeredComponents &&
                          t._registeredComponents.add(n);
                    }),
                    (h._ssrRegister = l))
                  : s && (l = s),
                l)
              ) {
                var u = h.functional,
                  d = u ? h.render : h.beforeCreate;
                u
                  ? ((h._injectStyles = l),
                    (h.render = function (t, e) {
                      return l.call(e), d(t, e);
                    }))
                  : (h.beforeCreate = d ? [].concat(d, l) : [l]);
              }
              return { esModule: a, exports: r, options: h };
            };
          },
          function (t, e) {
            var i = function () {
              (window.cancelAnimationFrame = (function () {
                return (
                  window.cancelAnimationFrame ||
                  window.webkitCancelAnimationFrame ||
                  window.mozCancelAnimationFrame ||
                  window.oCancelAnimationFrame ||
                  window.msCancelAnimationFrame ||
                  function (t) {
                    return window.clearTimeout(t);
                  }
                );
              })()),
                (window.requestAnimationFrame = (function () {
                  return (
                    window.requestAnimationFrame ||
                    window.webkitRequestAnimationFrame ||
                    window.mozRequestAnimationFrame ||
                    window.oRequestAnimationFrame ||
                    window.msRequestAnimationFrame ||
                    function (t) {
                      return window.setTimeout(t, 1e3 / 60);
                    }
                  );
                })());
            };
            t.exports = i;
          },
          function (t, e) {
            var i = function (t, e) {
              if (t === e) return !0;
              if (t.length !== e.length) return !1;
              for (var i = 0; i < t.length; ++i) if (t[i] !== e[i]) return !1;
              return !0;
            };
            t.exports = i;
          },
          function (t, e) {
            function i() {
              Array.isArray ||
                (Array.isArray = function (t) {
                  return "[object Array]" === Object.prototype.toString.call(t);
                });
              var t = void 0,
                e = void 0,
                o = void 0,
                n = void 0,
                a = void 0,
                r = void 0,
                c = 1,
                l = arguments[0] || {},
                h = !1,
                u = arguments.length;
              if (
                ("boolean" == typeof l &&
                  ((h = l), (l = arguments[1] || {}), c++),
                "object" !== (void 0 === l ? "undefined" : s(l)) &&
                  "function" != typeof l &&
                  (l = {}),
                c === u)
              )
                return l;
              for (; c < u; c++)
                if (null != (e = arguments[c]))
                  for (t in e)
                    (o = l[t]),
                      (n = e[t]),
                      (a = Array.isArray(n)),
                      h &&
                      n &&
                      ("object" === (void 0 === n ? "undefined" : s(n)) || a)
                        ? (a
                            ? ((a = !1), (r = o && Array.isArray(o) ? o : []))
                            : (r =
                                o &&
                                "object" === (void 0 === o ? "undefined" : s(o))
                                  ? o
                                  : {}),
                          (l[t] = i(h, r, n)))
                        : void 0 !== n && (l[t] = n);
              return l;
            }
            var s =
              "function" == typeof Symbol && "symbol" == typeof Symbol.iterator
                ? function (t) {
                    return typeof t;
                  }
                : function (t) {
                    return t &&
                      "function" == typeof Symbol &&
                      t.constructor === Symbol &&
                      t !== Symbol.prototype
                      ? "symbol"
                      : typeof t;
                  };
            t.exports = i;
          },
          function (t, e, i) {
            "use strict";
            var s = function () {
                var t = this,
                  e = t.$createElement,
                  i = t._self._c || e;
                return i("div", { ref: "wrap" }, [
                  t.navigation
                    ? i(
                        "div",
                        {
                          class: t.leftSwitchClass,
                          style: t.leftSwitch,
                          on: { click: t.leftSwitchClick },
                        },
                        [t._t("left-switch")],
                        2
                      )
                    : t._e(),
                  t._v(" "),
                  t.navigation
                    ? i(
                        "div",
                        {
                          class: t.rightSwitchClass,
                          style: t.rightSwitch,
                          on: { click: t.rightSwitchClick },
                        },
                        [t._t("right-switch")],
                        2
                      )
                    : t._e(),
                  t._v(" "),
                  i(
                    "div",
                    {
                      ref: "realBox",
                      style: t.pos,
                      on: {
                        mouseenter: t.enter,
                        mouseleave: t.leave,
                        touchstart: t.touchStart,
                        touchmove: t.touchMove,
                        touchend: t.touchEnd,
                      },
                    },
                    [
                      i(
                        "div",
                        { ref: "slotList", style: t.float },
                        [t._t("default")],
                        2
                      ),
                      t._v(" "),
                      i("div", {
                        style: t.float,
                        domProps: { innerHTML: t._s(t.copyHtml) },
                      }),
                    ]
                  ),
                ]);
              },
              o = [],
              n = { render: s, staticRenderFns: o };
            e.a = n;
          },
        ]).default;
      });
    },
    f51a: function (t, e, i) {},
  },
]);
