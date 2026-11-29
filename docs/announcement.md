{
  "style": "dialog",
  "title": "公告测试",
  "summary": "按钮文字即所测 action，可连续点",
  "show": "always",
  "button": [
    {
      "text": "dialog：三层嵌套",
      "actions": [
        {
          "action": "dialog",
          "data": {
            "title": "第二层",
            "summary": "close 只退这一层",
            "markdown": "- close：退一层\n- closeAll：连公告一起关\n- break：终止后续动作",
            "button": [
              {
                "text": "再拉一层",
                "actions": [
                  {
                    "action": "dialog",
                    "data": {
                      "title": "第三层",
                      "markdown": "最多三层，第四层退化成 close。",
                      "button": [ { "text": "close：退一层", "actions": [ { "action": "close" } ] } ]
                    }
                  }
                ]
              },
              { "text": "break：后面不执行", "actions": [ { "action": "toast", "data": { "text": "这句会被 break 拦下" } }, { "action": "break" }, { "action": "toast", "data": { "text": "这句永远看不到" } } ] },
              { "text": "closeAll：全关", "actions": [ { "action": "closeAll" } ], "primary": true }
            ]
          }
        }
      ]
    },
    {
      "text": "toast / copy / share / url",
      "actions": [
        { "action": "toast", "data": { "text": "toast：依次执行不打断" } },
        { "action": "copy", "data": { "text": "ilife798-2026" } },
        { "action": "share", "data": { "text": "https://github.com/ilife798/ilife798" } },
        { "action": "url", "data": { "url": "https://github.com/ilife798/ilife798" } }
      ]
    },
    {
      "text": "nav / refresh / update",
      "actions": [
        { "action": "nav", "data": { "url": "com.github.ilife798://score" } },
        { "action": "toast", "data": { "text": "nav 走应用内路由" } },
        { "action": "refresh" },
        { "action": "update" }
      ]
    }
  ]
}

# 公告渲染测试

测试用公告：顶部 JSON 决定标题与按钮动作，下面的正文覆盖全部 Markdown 语法，逐项对照即可。

## 一、行内样式

段落里可以混排 **加粗**、*斜体*、***加粗斜体***、~~删除线~~、`行内代码`，以及 __等价加粗__ 与 _等价斜体_ 两种下划线写法。

需要原样显示的符号用反斜杠转义：\*这不是斜体\*、\`这不是代码\`、\# 这不是标题。

行内代码里还能嵌反引号：`` `code` ``，样式也可以叠加：**加粗里的 `code`** 与 [链接里的 **加粗**](https://github.com/ilife798/ilife798)。

## 二、链接

五种写法都要可点：[行内链接](https://github.com/ilife798/ilife798)、[带标题的链接](https://github.com/ilife798/ilife798 "项目主页")、[引用式链接][repo]、[简写引用]、[文末定义][repo]。自动链接 <https://github.com/ilife798/ilife798> 与裸地址 https://example.com 也应识别。

未在文末定义的引用保持原样显示：[未定义引用]。

## 三、换行

中文的软换行
会把两行接成一段，中间不插空格。

行尾两个空格触发硬换行，下一行会真正另起一行：  
这是硬换行之后的第二行。

反斜杠结尾同样能换行：\
这也是硬换行之后的第三行。

## 四、标题层级

### 三级标题

#### 四级标题

##### 五级标题

###### 六级标题

Setext 一级标题
===============

Setext 二级标题
---------------

## 五、列表

紧凑无序列表：

- 第一项
- 第二项，含 **加粗** 与 `代码`
- 第三项
  - 嵌套第二层
    - 嵌套第三层

松散无序列表（项内多段）：

- 第一段

  同一项的第二段，用来说明松散列表的间距。

- 另一个列表项

有序列表：

1. 第一步
2. 第二步
3. 第三步

自定义起始序号：

5. 从五开始
6. 接着六
7. 最后七

任务列表：

- [x] 已完成的任务
- [ ] 未完成的任务

## 六、引用

> 单行引用，含 **加粗** 与 `代码`。
>
> 引用里的第二段，带一个 [链接](https://github.com/ilife798/ilife798)。
>
> - 引用里的列表
> - 第二项
>
> > 嵌套引用再套一层。

## 七、代码块

带语言标记的围栏（Kotlin）：

```kotlin
fun greet(name: String): String {
    val message = "你好，$name"
    return message
}
```

波浪线围栏同样可用：

~~~text
用 ~~~ 包裹的代码块，内容里的 ` 和 * 都不会被当成语法。
~~~

四空格缩进的代码块：

    // 缩进式代码块
    println("indented code")

## 八、表格

| 左对齐 | 居中 | 右对齐 |
| :----- | :----: | -----: |
| 普通文本 | **加粗** | `代码` |
| 含 [链接](https://github.com/ilife798/ilife798) | ~~删除线~~ | 末尾 |
| 空单元格 |  | 结尾 |

## 九、图片

图片可以独占一行：

![浅色主题主界面](https://raw.githubusercontent.com/ilife798/ilife798/main/docs/light/1.png)

也可以和文字混排：下图是深色主题界面 ![深色主题主界面](https://raw.githubusercontent.com/ilife798/ilife798/main/docs/dark/1.png) 渲染效果如上。

## 十、分隔线

---

***

___

## 十一、综合

> 本项目为非官方项目，仅供学习研究使用。
>
> 若有问题或建议，欢迎在 [仓库](https://github.com/ilife798/ilife798/issues) 提 Issue。

[repo]: https://github.com/ilife798/ilife798 "ilife798 仓库"
[简写引用]: https://github.com/ilife798/ilife798
