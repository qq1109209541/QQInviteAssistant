package com.example.qqinvite

import android.app.Activity
import android.app.AlertDialog
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {
    private val friends = mutableListOf<String>()
    private val groups = mutableListOf<String>()
    private val selectedFriends = linkedSetOf<String>()
    private val selectedGroups = linkedSetOf<String>()
    private val friendChecks = mutableMapOf<String, CheckBox>()
    private val groupChecks = mutableMapOf<String, CheckBox>()
    private lateinit var friendList: LinearLayout
    private lateinit var groupList: LinearLayout
    private lateinit var status: TextView
    private lateinit var count: TextView
    private lateinit var nextButton: Button
    private var queue: List<Pair<String, String>> = emptyList()
    private var queueIndex = 0

    private val blue = Color.rgb(18f, 184f, 232f)
    private val dark = Color.rgb(31f, 43f, 54f)
    private val gray = Color.rgb(238f, 238f, 238f)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
    }

    private fun render() {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(Color.rgb(250f,250f,250f)) }
        val header = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(18, 18, 18, 16); setBackgroundColor(blue) }
        header.addView(label("QQ 群邀请助手", 21f, Color.WHITE, true))
        header.addView(label("好友选择 · 群聊管理 · 人工确认", 12f, Color.WHITE))
        root.addView(header)

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(14, 12, 14, 12) }
        status = label("辅助服务：未检查", 14f, Color.rgb(50f,140f,75f)); content.addView(status)
        val access = button("开启无障碍辅助权限") { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        content.addView(access)
        content.addView(label("说明：辅助服务只检测是否进入QQ，不读取页面内容、不自动点击。每次邀请都由你在QQ内手动完成。", 12f, Color.DKGRAY).apply { setPadding(2,8,2,12) })

        content.addView(sectionTitle("1 · 好友（手动维护名单）"))
        content.addView(button("＋ 添加好友备注") { addNameDialog("添加好友", friends, ::rebuildFriends) })
        count = label("已选 0 位好友", 13f, blue); content.addView(count)
        friendList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(friendList)

        content.addView(sectionTitle("2 · 目标群聊（手动维护名单）"))
        content.addView(button("＋ 添加群聊名称") { addNameDialog("添加群聊", groups, ::rebuildGroups) })
        groupList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(groupList)

        content.addView(sectionTitle("3 · 邀请辅助"))
        content.addView(label("每次只处理一组‘好友—群聊’。打开QQ后，请自行找到对应群聊并在QQ界面确认邀请。", 13f, Color.DKGRAY))
        nextButton = button("生成邀请任务") { prepareQueue() }
        content.addView(nextButton)
        content.addView(button("打开 QQ") { openQq() })
        content.addView(button("我已在 QQ 完成本次邀请") { markCurrentDone() })
        content.addView(button("停止 / 清空当前任务") { queue = emptyList(); queueIndex = 0; status.text = "任务已停止"; nextButton.text = "生成邀请任务" })
        content.addView(label("安全提示：请只邀请愿意加入的好友，并遵守QQ平台规则。", 12f, Color.GRAY).apply { setPadding(0,12,0,12) })
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        rebuildFriends(); rebuildGroups(); updateAccessibilityStatus()
    }

    private fun label(text: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
        this.text = text; textSize = size; setTextColor(color); if (bold) setTypeface(null, Typeface.BOLD)
    }

    private fun sectionTitle(text: String) = TextView(this).apply {
        this.text = text; textSize = 16f; setTextColor(dark); setTypeface(null, Typeface.BOLD)
        setPadding(2, 18, 2, 8)
    }

    private fun button(text: String, action: () -> Unit) = Button(this).apply {
        this.text = text; isAllCaps = false; textSize = 14f
        setOnClickListener { action() }
        layoutParams = LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = 6 }
    }

    private fun addNameDialog(title: String, target: MutableList<String>, onAdded: () -> Unit) {
        val input = EditText(this).apply { hint = "输入名称或备注" }
        AlertDialog.Builder(this).setTitle(title).setView(input)
            .setNegativeButton("取消", null)
            .setPositiveButton("添加") { _, _ ->
                val value = input.text.toString().trim()
                if (value.isNotEmpty() && !target.contains(value)) { target.add(value); onAdded() }
            }.show()
    }

    private fun rebuildFriends() {
        friendChecks.clear(); friendList.removeAllViews()
        friends.forEach { name ->
            val cb = CheckBox(this).apply { text = name; textSize = 14f; isChecked = selectedFriends.contains(name) }
            cb.setOnCheckedChangeListener { _, checked -> if (checked) selectedFriends.add(name) else selectedFriends.remove(name); updateCount() }
            friendChecks[name] = cb; friendList.addView(cb)
        }
        updateCount()
    }

    private fun rebuildGroups() {
        groupChecks.clear(); groupList.removeAllViews()
        groups.forEach { name ->
            val cb = CheckBox(this).apply { text = name; textSize = 14f; isChecked = selectedGroups.contains(name) }
            cb.setOnCheckedChangeListener { _, checked -> if (checked) selectedGroups.add(name) else selectedGroups.remove(name) }
            groupChecks[name] = cb; groupList.addView(cb)
        }
    }

    private fun updateCount() { if (::count.isInitialized) count.text = "已选 ${selectedFriends.size} 位好友" }

    private fun prepareQueue() {
        if (selectedFriends.isEmpty() || selectedGroups.isEmpty()) {
            Toast.makeText(this, "请至少选择一位好友和一个群聊", Toast.LENGTH_SHORT).show(); return
        }
        val pairs = mutableListOf<Pair<String, String>>()
        selectedGroups.forEach { group -> selectedFriends.forEach { friend -> pairs.add(friend to group) } }
        queue = pairs; queueIndex = 0
        showCurrentTask()
    }

    private fun showCurrentTask() {
        if (queueIndex >= queue.size || queue.isEmpty()) {
            status.text = "当前任务已完成"; nextButton.text = "生成邀请任务"; return
        }
        val (friend, group) = queue[queueIndex]
        AlertDialog.Builder(this).setTitle("请确认本次邀请")
            .setMessage("好友：$friend\n目标群：$group\n\n点击‘打开QQ’后，请在QQ中自行完成邀请和最终确认。")
            .setNegativeButton("取消任务") { _, _ -> queue = emptyList(); queueIndex = 0; status.text = "任务已取消" }
            .setPositiveButton("打开 QQ") { _, _ -> openQq(); status.text = "待你在QQ中手动完成：$friend → $group" }
            .show()
        nextButton.text = "当前 ${queueIndex + 1}/${queue.size} · 查看本次确认"
    }

    private fun markCurrentDone() {
        if (queue.isEmpty() || queueIndex >= queue.size) {
            Toast.makeText(this, "请先生成邀请任务", Toast.LENGTH_SHORT).show(); return
        }
        AlertDialog.Builder(this).setTitle("确认记录")
            .setMessage("请确认你已在QQ内完成本次操作。是否记录为已完成？")
            .setNegativeButton("还没有", null)
            .setPositiveButton("已完成") { _, _ ->
                queueIndex++
                if (queueIndex < queue.size) showCurrentTask() else { status.text = "任务已完成（${queue.size} 条人工确认记录）"; queue = emptyList(); queueIndex = 0; nextButton.text = "生成邀请任务" }
            }.show()
    }

    private fun openQq() {
        val launch = packageManager.getLaunchIntentForPackage("com.tencent.mobileqq")
            ?: packageManager.getLaunchIntentForPackage("com.tencent.tim")
        if (launch != null) startActivity(launch) else Toast.makeText(this, "未检测到QQ，请先安装并登录QQ", Toast.LENGTH_LONG).show()
    }

    private fun updateAccessibilityStatus() {
        val expected = ComponentName(this, QqAssistService::class.java).flattenToString()
        val enabled = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).orEmpty()
        status.text = if (enabled.contains(expected)) "辅助服务：已开启 ✓" else "辅助服务：未开启"
    }

    override fun onResume() { super.onResume(); if (::status.isInitialized) updateAccessibilityStatus() }
}
