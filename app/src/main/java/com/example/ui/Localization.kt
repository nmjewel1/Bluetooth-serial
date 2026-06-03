package com.example.ui

import com.example.viewmodel.AppLanguage

object Localization {
    fun get(key: String, lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.BANGLA -> banglaStrings[key] ?: englishStrings[key] ?: key
            AppLanguage.ENGLISH -> englishStrings[key] ?: key
        }
    }

    private val banglaStrings = mapOf(
        // Tabs
        "tab_devices" to "ডিভাইস",
        "tab_terminal" to "টার্মিনাল",
        "tab_macros" to "ম্যাক্রোস",
        "tab_about" to "ডেভেলপার",

        // Device List Screen
        "devices_header_title" to "ব্লুটুথ ডিভাইস সমূহ",
        "devices_header_subtitle" to "ডিভাইস এর সাথে কানেক্ট করুন",
        "devices_rescan" to "রিস্ক্যান",
        "devices_permission_required" to "ব্লুটুথ সংযোগের জন্য অনুমতি প্রয়োজন",
        "devices_permission_desc" to "Android 12 বা তার বেশি সংস্করণে ব্লুটুথ স্ক্যান ও কানেক্ট করার জন্য পারমিশন দিতে হবে।",
        "devices_grant_permission" to "অনুমতি দিন (Grant Permissions)",
        "devices_title_virtual" to "সরাসরি টেস্ট করার ভার্চুয়াল মডিউল (Virtual Modules)",
        "devices_title_paired" to "আপনার ফোনের পেয়ার্ড ব্লুটুথ ডিভাইস (Paired Hardware)",
        "devices_no_paired_devices" to "ফোনের সেটিংসে কোনো পেয়ার্ড ডিভাইস নেই।\nভার্চুয়াল মডিউল সিলেক্ট করে সরাসরি টেস্ট করুন!",
        "devices_simulation_tag" to "সিমুলেশন",
        "devices_virtual_board" to "ভার্চুয়াল আরডুইনো বোর্ড",
        "button_disconnect" to "বিচ্ছিন্ন করুন",
        "devices_auto_reconnect_title" to "অটো-কানেক্ট (Auto-reconnect)",
        "devices_auto_reconnect_desc" to "সীমার মধ্যে এলে বা অ্যাপ খুললে মডিউলে অটো কানেক্ট করুন",
        "devices_auto_reconnect_target" to "টার্গেটঃ",

        // Connection Banner States
        "conn_status_disconnected" to "কোনো কানেকশন অ্যাক্টিভ নেই (Not Connected)",
        "conn_status_connecting" to "সংযোগ স্থাপন করা হচ্ছে... (Connecting...)",
        "conn_status_device" to "ডিভাইস",
        "conn_status_simulator_active" to "সিমুলেটর মোড (Simulator Active)",
        "conn_mac_prefix" to "ম্যাক: ",

        // Terminal Screen
        "terminal_header_title" to "সিরিয়াল টার্মিনাল",
        "terminal_status_connecting" to "সংযুক্ত হচ্ছে...",
        "terminal_status_disconnected" to "অফলাইন (Disconnected)",
        "terminal_empty_log" to "টার্মিনাল খালি। ডাটা রিসিভ বা সেন্ড করলে এখানে দেখতে পাবেন।\n(Console quiet. Awaiting transmission...)",
        "terminal_autoscroll" to "অটো-স্ক্রল",
        "terminal_quick_command" to "দ্রুত কমান্ডঃ",
        "terminal_line_ending" to "লাইন শেষ চিহ্ন:",
        "terminal_send_hex" to "HEX প্রেরণ",
        "terminal_enter_command" to "কমান্ড লিখুন...",
        "terminal_enter_command_hex" to "HEX (e.g. FF 01 FE)",
        "terminal_enter_command_placeholder" to "কমান্ড লিখুন...",
        "terminal_log_system" to "সিস্টেম",

        // Macros Screen
        "macros_header_title" to "কমান্ড ম্যাক্রোস",
        "macros_header_subtitle" to "দ্রুত পাঠানোর জন্য শর্টকাট বাটন",
        "macros_button_add" to "যোগ করুন",
        "macros_empty_title" to "কোনো ম্যাক্রো তৈরি করা নেই",
        "macros_empty_desc" to "উপরের '+' বাটনে ট্যাপ করে নতুন শর্টকাট কি তৈরি করুন।",
        "macros_button_create" to "নতুন ম্যাক্রো কী তৈরি করুন",
        "macros_dialog_title" to "নতুন ম্যাক্রো কী তৈরি করুন",
        "macros_dialog_label_hint" to "বাটন নাম (যেমন: এলইডি অন 💡)",
        "macros_dialog_command_hint" to "সিরিয়াল পে-লোড (যেমন: LED:ON\\n)",
        "macros_dialog_hex_checkbox" to "HEX মোডে প্রেরণ করুন",
        "macros_dialog_theme_color" to "বাটন থিম কালার সিলেক্ট করুনঃ",
        "macros_dialog_create_button" to "তৈরি করুন",
        "macros_dialog_cancel_button" to "বাতিল",

        "about_header_title" to "ডেভেলপার পরিচিতি",
        "about_header_subtitle" to "অ্যাপের নির্মাতা ও যোগাযোগের মাধ্যমসমূহ",
        "about_developer_name" to "জুয়েল রানা (Jewel Rana)",
        "about_developer_tag" to "অ্যান্ড্রয়েড এবং আইওটি ডেভেলপার",
        "about_developer_bio" to "সিরিয়াল ব্লুটুথ সংযোগে পারদর্শী এবং নতুন নতুন মেকার প্রজেক্ট বানাতে ভালোবাসেন। যেকোনো আরডুইনো বা ব্লুটুথ প্রজেক্টের প্রয়োজনে আমাদের সাথে যোগাযোগ করুন!",
        "about_connect_title" to "সোশ্যাল মিডিয়া লিংকসমূহ",
        "about_facebook_action" to "ফেসবুকে যুক্ত হোন",
        "about_whatsapp_action" to "হোয়াটসঅ্যাপে মেসেজ দিন",
        "about_telegram_action" to "টেলিগ্রামে মেসেজ দিন",
        "about_email_action" to "ইমেইল পাঠান",
        "about_no_app_error" to "এই অ্যাকশনটি সম্পন্ন করার মতো কোনো উপযুক্ত অ্যাপ পাওয়া যায়নি!"
    )

    private val englishStrings = mapOf(
        // Tabs
        "tab_devices" to "Devices",
        "tab_terminal" to "Terminal",
        "tab_macros" to "Macros",
        "tab_about" to "About Me",

        // Device List Screen
        "devices_header_title" to "Bluetooth Devices",
        "devices_header_subtitle" to "Connect to a Bluetooth device",
        "devices_rescan" to "Rescan",
        "devices_permission_required" to "Bluetooth Permissions Required",
        "devices_permission_desc" to "Android 12 or above requires permissions to scan and connect to Bluetooth devices.",
        "devices_grant_permission" to "Grant Permissions",
        "devices_title_virtual" to "Direct Testing Virtual Modules",
        "devices_title_paired" to "Paired Bluetooth Devices (Hardware)",
        "devices_no_paired_devices" to "No paired devices on your phone.\nSelect a Virtual Module to try it out instantly!",
        "devices_simulation_tag" to "Simulation",
        "devices_virtual_board" to "Virtual Arduino Board",
        "button_disconnect" to "Disconnect",
        "devices_auto_reconnect_title" to "Auto-Reconnect",
        "devices_auto_reconnect_desc" to "Auto connects when app is opened or device is in range",
        "devices_auto_reconnect_target" to "Target:",

        // Connection Banner States
        "conn_status_disconnected" to "Not Connected",
        "conn_status_connecting" to "Connecting...",
        "conn_status_device" to "Device",
        "conn_status_simulator_active" to "Simulator Active",
        "conn_mac_prefix" to "MAC: ",

        // Terminal Screen
        "terminal_header_title" to "Serial Terminal",
        "terminal_status_connecting" to "Connecting...",
        "terminal_status_disconnected" to "Disconnected",
        "terminal_empty_log" to "Terminal is empty. Output log will appear here when data is transmitted.\n(Console quiet. Awaiting transmission...)",
        "terminal_autoscroll" to "Auto-Scroll",
        "terminal_quick_command" to "Quick Commands:",
        "terminal_line_ending" to "Line Ending:",
        "terminal_send_hex" to "HEX Mode",
        "terminal_enter_command" to "Enter command...",
        "terminal_enter_command_hex" to "HEX (e.g. FF 01 FE)",
        "terminal_enter_command_placeholder" to "Enter command...",
        "terminal_log_system" to "System",

        // Macros Screen
        "macros_header_title" to "Command Macros",
        "macros_header_subtitle" to "Shortcuts for speedy transmission",
        "macros_button_add" to "Add Key",
        "macros_empty_title" to "No macros created yet",
        "macros_empty_desc" to "Tap the '+' button above to create a new shortcut key.",
        "macros_button_create" to "Create New Macro Key",
        "macros_dialog_title" to "Create New Macro Key",
        "macros_dialog_label_hint" to "Button label (e.g. LED ON 💡)",
        "macros_dialog_command_hint" to "Serial command (e.g. LED:ON\\n)",
        "macros_dialog_hex_checkbox" to "Send in HEX Mode",
        "macros_dialog_theme_color" to "Select layout theme color:",
        "macros_dialog_create_button" to "Create",
        "macros_dialog_cancel_button" to "Cancel",

        "about_header_title" to "About Developer",
        "about_header_subtitle" to "Creator details and social communication networks",
        "about_developer_name" to "Jewel Rana",
        "about_developer_tag" to "Android & IoT Developer",
        "about_developer_bio" to "Specialized in serial Bluetooth communication and building user-friendly Arduino controllers. Feel free to contact me for raw hardware Integrations!",
        "about_connect_title" to "Connect via Social Media",
        "about_facebook_action" to "Connect on Facebook",
        "about_whatsapp_action" to "Chat on WhatsApp",
        "about_telegram_action" to "Message on Telegram",
        "about_email_action" to "Send an Email",
        "about_no_app_error" to "No suitable application was found to open this link!"
    )
}
