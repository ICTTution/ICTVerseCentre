package com.ictverse.lab
data class Lesson(val title: String, val bn: String, val code: String, val task: String)
val lessons = listOf(
    Lesson("Introduction & structure", "HTML (HyperText Markup Language) দিয়ে webpage-এর গঠন তৈরি হয়। <head>-এ তথ্য, <body>-তে দৃশ্যমান অংশ থাকে।\nExam tip: HTML programming language নয়, markup language।",
        "<!DOCTYPE html>\n<html>\n<head><title>My Page</title></head>\n<body>Hello ICT</body>\n</html>", "নিজের নাম দেখাও।"),
    Lesson("Tags, headings, lines", "Element = opening tag + content + closing tag। Attribute অতিরিক্ত তথ্য দেয়। Heading: h1–h6, paragraph: p, line break: br, horizontal rule: hr।\nExam tip: br ও hr হলো empty element।",
        "<h1 align=\"center\">ICT</h1>\n<p>Line one<br>Line two</p>\n<hr>", "একটি h2 ও দুটি p লেখো।"),
    Lesson("Formatting & color", "Text formatting: b, i, u, sup, sub। Styling: style attribute।\nExam tip: H₂O লিখতে sub, x² লিখতে sup।",
        "<p style=\"color:teal; background:#eee\">\n  <b>Bold</b> <i>Italic</i> <u>Underline</u> H<sub>2</sub>O x<sup>2</sup>\n</p>", "(a+b)² সূত্রটি লেখো।"),
    Lesson("Links & images", "Hyperlink: a tag-এর href। Image: img tag-এর src, alt, width, height।\nনিরাপত্তার জন্য preview-তে external link ও online image বন্ধ।",
        "<a href=\"#end\">Go to end</a><br>\n<img src=\"photo.jpg\" alt=\"My photo\" width=\"150\">\n<p id=\"end\">End</p>", "নিজের alt text দাও।"),
    Lesson("Lists", "Ordered list: ol, unordered list: ul, প্রতিটি item: li।\nExam tip: ol-এর type হতে পারে 1, A, a, I, i।",
        "<ol type=\"I\">\n  <li>Bangla</li>\n  <li>ICT</li>\n</ol>\n<ul><li>Pen</li></ul>", "একটি nested list বানাও।"),
    Lesson("Tables: rowspan, colspan", "table, row: tr, heading: th, cell: td। colspan পাশাপাশি column, rowspan উপর-নিচের row যুক্ত করে।\nExam tip: আগে খাতায় ঘর এঁকে নাও।",
        "<table border=\"1\">\n  <tr><th colspan=\"2\">Result</th></tr>\n  <tr><td rowspan=\"2\">Rina</td><td>ICT</td></tr>\n  <tr><td>Math</td></tr>\n</table>", "৩ column-এর table বানাও।"),
    Lesson("Forms: text & choices", "form user input নেয়। input type: text, password, radio, checkbox।\nExam tip: একই group-এর radio-র name একই হবে।",
        "<form>\n  Name: <input type=\"text\"><br>\n  Password: <input type=\"password\"><br>\n  <input type=\"radio\" name=\"g\">Male\n  <input type=\"radio\" name=\"g\">Female<br>\n  <input type=\"checkbox\">ICT\n</form>", "দুটি checkbox যোগ করো।"),
    Lesson("Select, textarea, file, buttons", "Dropdown: select ও option। বড় লেখা: textarea। File: input type=file (preview-তে file খোলা বন্ধ)। submit পাঠায়, reset মুছে দেয়।",
        "<form>\n  <select><option>Science</option><option>Arts</option></select><br>\n  <textarea rows=\"3\"></textarea><br>\n  <input type=\"file\"><br>\n  <input type=\"submit\"> <input type=\"reset\">\n</form>", "একটি address box যোগ করো।")
)
data class Challenge(val task: String, val need: List<String>, val hint: String, val solution: String)
val challenges = listOf(
    Challenge("Create a heading and a paragraph.", listOf("<h1", "</h1>", "<p", "</p>"), "h1 ও p", "<h1>ICT</h1>\n<p>Hello</p>"),
    Challenge("Create an ordered list of five subjects.", listOf("<ol", "<li", "</ol>"), "ol-এর ভিতরে ৫টি li",
        "<ol><li>Bangla</li><li>English</li><li>ICT</li><li>Physics</li><li>Math</li></ol>"),
    Challenge("Create a student table with three columns.", listOf("<table", "<tr", "<th", "<td"), "প্রতি tr-এ ৩টি cell",
        "<table border=\"1\"><tr><th>Roll</th><th>Name</th><th>GPA</th></tr><tr><td>1</td><td>Rina</td><td>5</td></tr></table>"),
    Challenge("Create a table using colspan and rowspan.", listOf("<table", "colspan", "rowspan"), "Lesson 6 দেখো", lessons[5].code),
    Challenge("Registration form: name, password, gender, subject, address, submit.",
        listOf("<form", "type=\"text\"", "password", "radio", "<select", "<textarea", "submit"), "input, select, textarea",
        "<form>\nName <input type=\"text\"><br>\nPassword <input type=\"password\"><br>\n<input type=\"radio\" name=\"g\">Male <input type=\"radio\" name=\"g\">Female<br>\n<select><option>ICT</option></select><br>\nAddress <textarea></textarea><br>\n<input type=\"submit\">\n</form>")
)
data class Mcq(val q: String, val options: List<String>, val answer: Int, val why: String)
val mcqs = listOf(
    Mcq("HTML-এর পূর্ণরূপ কী?", listOf("HyperText Markup Language", "High Text Machine Language", "HyperTool Multi Language", "Home Text Markup Language"), 0, "HTML একটি markup language।"),
    Mcq("সবচেয়ে বড় heading কোনটি?", listOf("<h6>", "<h1>", "<head>", "<big>"), 1, "h1 সবচেয়ে বড়, h6 সবচেয়ে ছোট।"),
    Mcq("Hyperlink-এর attribute কোনটি?", listOf("src", "alt", "href", "link"), 2, "href গন্তব্যের ঠিকানা দেয়।"),
    Mcq("দুটি column যুক্ত করে কোনটি?", listOf("rowspan", "cellpadding", "border", "colspan"), 3, "colspan=\"2\" দুটি column যুক্ত করে।"),
    Mcq("কোনটি empty element?", listOf("<p>", "<br>", "<b>", "<ol>"), 1, "br-এর closing tag নেই।")
)
