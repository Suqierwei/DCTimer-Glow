package com.dctimer.glow;

import android.content.Context;

import androidx.appcompat.app.AlertDialog;

import com.dctimer.APP;
import com.dctimer.adapter.SettingAdapter;

import java.util.Locale;

/** Per-setting ⓘ help, written in plain language for both zh and en users. */
public final class GlowHelp {
    private GlowHelp() {
    }

    private static boolean prefersChinese() {
        if (APP.appLanguage == 2 || APP.appLanguage == 3) return true;
        if (APP.appLanguage == 1) return false;
        String language = Locale.getDefault().getLanguage();
        return "zh".equalsIgnoreCase(language);
    }

    public static void show(Context context, String title, int settingId) {
        boolean zh = prefersChinese();
        new com.dctimer.activity.GlassDialogBuilder(context)
                .setTitle("ⓘ  " + title)
                .setMessage(settingId==SettingAdapter.ST_GLOW_IMPORT ? context.getString(com.dctimer.R.string.gp_import_help) :
                        settingId==SettingAdapter.ST_GLOW_EXPORT ? context.getString(com.dctimer.R.string.gp_share) : describe(settingId, zh))
                .setPositiveButton(zh ? "知道啦" : "Got it", null)
                .show();
    }

    @SuppressWarnings("SwitchLabeledRuleCanBeRemovedForAutomaticEnumSwitch")
    public static String describe(int id, boolean zh) {
        switch (id) {
            case SettingAdapter.ST_GLOW_PRESET:
                return zh ? "在顶部分类标签（Glow 原创、龙族、东方Project、原神、星穹铁道、绝区零、明日方舟、蔚蓝档案、鸣潮、宝可梦）里切换题材，点封面预览插画、推荐字体、界面皮肤和音效。应用主题会同时切换配套图标、界面纸色、字距与音色；试听依次播放起表和停表声。应用后可用媒体背景开关恢复之前的图片或视频。勾选推荐搭配会重设计时与公式的文字设置。"
                        : "Choose a category tab (Glow originals, Dragon Raja, Touhou, Genshin, Star Rail, ZZZ, Arknights, Blue Archive, Wuthering Waves, Pokémon) and tap a cover to preview its artwork, type, interface skin and sound bank. Apply also switches the matching launcher icon, paper colour, tracking and timbre. Listen plays start and stop. Apply hides custom media without deleting it; the optional style reset clears timer and scramble overrides.";
            case SettingAdapter.ST_GLOW_BACKGROUND:
                return zh ? "自定义主背景。可选择本机图片（可拖动、双指缩放取景），或选择本机视频（静音循环播放，支持 MP4/WebM 等系统可解码格式）。背景文件仅在本机读取，不会上传；也可清除媒体背景回到动漫主题。"
                        : "Customise the main background with a local image (drag and pinch to frame it) or a local video (muted, looping; any format your device can decode). Media stays on your device, and you can clear it to return to the anime theme.";
            case SettingAdapter.ST_TIMER_FONT:
                return zh ? "单独选择计时数字的字体。内置 8 种：等宽、衬线、无衬线、CCT、数码管1、数码管2，以及新增的 Fredoka 圆体和站酷快乐体。改字体不会影响公式显示。"
                        : "Pick the timer digit typeface independently: monospace, serif, sans-serif, CCT, two LCD styles, plus rounded Fredoka and playful ZCOOL KuaiLe. Formula text keeps its own typeface.";
            case SettingAdapter.ST_GLOW_TIMER_COLOR:
                return zh ? "单独设置计时数字的颜色（随时钟状态变化的准备绿/提示红仍保留）。点“重置”恢复跟随界面文字颜色。"
                        : "Set the timer digits' colour independently. Green ready and red/yellow hold cues are preserved; Reset returns to the interface text colour.";
            case SettingAdapter.ST_GLOW_TIMER_ALPHA:
                return zh ? "单独调整计时数字的不透明度：0% 完全透明，100% 完全不透明。只影响计时数字（以及分段用时），不会改变背景或其他文字。"
                        : "Adjust timer digit opacity from 0% (invisible) to 100% (fully opaque). Only the timer and split-time text are affected.";
            case SettingAdapter.ST_TIMER_SIZE:
                return zh ? "调整计时数字大小，范围 30–160sp。插画主题会根据屏幕和读数长度自动缩小字号，公式字号单独设置。"
                        : "Resize the timer digits from 30 to 160 sp. Illustrated themes shrink long times to fit the screen. Formula size is separate.";
            case SettingAdapter.ST_GLOW_FORMULA_FONT:
                return zh ? "单独选择公式（打乱公式）文字的字体；八个选项与计时器字体相同。选择“默认”则继续遵循原来的“等宽打乱字体”开关。"
                        : "Pick a typeface just for the scramble formula. The eight choices match the timer fonts. Default follows the original monospace scramble switch.";
            case SettingAdapter.ST_GLOW_FORMULA_COLOR:
                return zh ? "单独设置公式文字颜色。智能魔方打乱进度中的提示高亮仍会保留自己的语义颜色；重置后跟随界面文字颜色。"
                        : "Set the formula text colour independently. Smart-cube progress hints keep their semantic highlight colours. Reset returns to the interface text colour.";
            case SettingAdapter.ST_GLOW_FORMULA_ALPHA:
                return zh ? "单独调整公式文字的不透明度：0% 完全透明，100% 完全不透明。与计时器透明度互不影响。"
                        : "Adjust formula opacity from 0% to 100%, independently of timer opacity.";
            case SettingAdapter.ST_GLOW_FORMULA_SIZE:
                return zh ? "单独调整公式字号范围 12–72sp。公式较长时会自动缩小以适配屏幕宽度，短公式可展示到所选字号；与计时器字号互不影响。"
                        : "Set the formula size from 12 to 72 sp. Long formulas auto-shrink to fit the screen width while short ones render at the chosen size. Timer size is independent.";
            case SettingAdapter.ST_GLOW_ICON:
                return zh ? "「切换内置图标」可以通过 Android 的 activity-alias 直接替换桌面上的应用图标，提供水晶魔方、六位原版角色及 40 套跨作品主题共 47 套内置图标；应用主题时会同步切换，也可在这里单独选择。切换后桌面图标可能需要几秒刷新，部分桌面可能让应用重新加载。\n\n「上传图片并裁切」用于自定义 512×512 图标：保存后会更新侧边抽屉，并可在 Android 8.0+ 固定为带该图标的桌面快捷方式。Android 不允许普通应用把任意运行时的位图写成安装包图标，所以上传图标仍以应用内图标/固定快捷方式呈现。"
                        : "Built-in icons can replace the actual launcher icon through Android activity aliases: all 47 theme icons are included, and applying a theme switches the launcher icon with it. The launcher may take a few seconds to refresh and some launchers reload the app.\n\nUpload image & crop creates a custom 512×512 icon for the side drawer and, on Android 8.0+, can pin a shortcut with that icon. Android does not allow a normal app to write an arbitrary runtime bitmap as its package icon, so uploaded icons remain in-app / pinned-shortcut icons.";
            case SettingAdapter.ST_GLOW_SND_INSPECT:
                return zh ? "开启 WCA 观察阶段的倒计时音效：进入观察时播放柔和的上行提示音；第 1–12 秒每秒一声轻“滴”（已开启原版 8 秒/12 秒语音时会避开这两秒，避免叠音）；第 13、14 秒升级为急促双响；到 15 秒（开始 +2 罚时）播放低音警告。仅对普通/手动计时且启用 WCA 观察、非盲拧打乱生效。"
                        : "Inspection countdown sounds for WCA observation: a soft ascending chime on entry; one gentle tick per second for seconds 1–12 (seconds 8 and 12 defer to the original voice alerts when those are on); urgent double-beeps at seconds 13 and 14; and a low warning when inspection reaches 15 s (+2 penalty). Applies to WCA inspection on non-blindfold scrambles.";
            case SettingAdapter.ST_GLOW_SND_START:
                return zh ? "正式起表时播放上行提示音，音色随主题变化。在「界面 → Glow 动漫主题」中可以先试听，再应用。"
                        : "Plays a rising cue when timing starts. The sound follows the theme. Use Listen in the theme gallery to preview it.";
            case SettingAdapter.ST_GLOW_SND_STOP:
                return zh ? "停表时播放与当前主题搭配的下行提示音，方便你听声确认停表。起表和停表音效可以分别开关。"
                        : "Plays a descending cue in the current theme when timing stops. Start and stop sounds have separate switches.";
            case SettingAdapter.ST_GLOW_SND_VOLUME:
                return zh ? "统一调节 Glow 新增音效（观察倒计时、开始、停止）的音量，0–100%；0 等于静音。原有 8 秒/12 秒观察语音或 TTS 提醒的音量沿用系统媒体音量。"
                        : "Master volume (0–100%, 0 = silent) for the new Glow effects: inspection countdown, start and stop. The original 8 s / 12 s voice or TTS alerts continue to use system media volume.";
            case SettingAdapter.ST_WCA:
                return zh ? "开启 WCA 观察阶段：长按准备后进入观察，再次长按并松开开始计时。" : "Enable the WCA inspection phase before timing.";
            case SettingAdapter.ST_INSPECTION_ALERT:
                return zh ? "在 WCA 观察阶段播放语音/提示音，帮助掌握 8 秒、12 秒等时间点。" : "Play inspection voice/beep prompts during WCA inspection.";
            case SettingAdapter.ST_TIME_FORMAT:
                return zh ? "选择成绩和计时时间的显示格式。" : "Choose how solve and timer durations are formatted.";
            case SettingAdapter.ST_DECIMAL_MARK:
                return zh ? "选择秒数的小数点符号（点号或逗号）。" : "Choose the decimal separator used for seconds.";
            case SettingAdapter.ST_ENTER_TIME:
                return zh ? "选择计时输入方式：触屏/键盘、手动输入、Stackmat 音频计时器或蓝牙硬件。" : "Choose the timing input: touch/keyboard, manual entry, Stackmat audio timer or Bluetooth hardware.";
            case SettingAdapter.ST_TIMER_UPDATE:
                return zh ? "选择计时过程中数字的刷新方式。" : "Choose how often timer digits refresh while running.";
            case SettingAdapter.ST_TIMER_ACCURACY:
                return zh ? "选择成绩精度：百分之一秒或千分之一秒。" : "Choose hundredths or thousandths of a second accuracy.";
            case SettingAdapter.ST_START_DELAY:
                return zh ? "调整按住准备到可以起表所需的延时；数值越大越不容易误触。" : "Set the hold delay before release-to-start; longer is safer against accidental starts.";
            case SettingAdapter.ST_MULTI_PHASE:
                return zh ? "分段计时：一局里多次触停可记录各阶段用时，便于分析分段。" : "Multi-phase timing records split times at each press.";
            case SettingAdapter.ST_SIMULATE_SS:
                return zh ? "模拟 Stackmat 风格的时间显示行为。" : "Simulate Stackmat-style display behaviour.";
            case SettingAdapter.ST_SHOW_STATS:
                return zh ? "在计时页左下角显示完成次数、最佳成绩与平均成绩。" : "Show solve count, best time and rolling averages in the timer corner.";
            case SettingAdapter.ST_DROP_TO_STOP:
                return zh ? "检测桌面震动：拍桌子也可以停止正在运行的计时。" : "Detect a table slap through the accelerometer to stop a running timer.";
            case SettingAdapter.ST_SENSITIVITY:
                return zh ? "调整拍桌停表的震动灵敏度，数值越大越敏感。" : "Change accelerometer sensitivity for slap-to-stop.";
            case SettingAdapter.ST_SMART_GYRO_FOLLOW:
                return zh ? "允许已适配的智能魔方用陀螺仪姿态跟随 3D 预览视角。" : "Let supported smart cubes drive the 3D preview view with gyroscope orientation.";
            case SettingAdapter.ST_SMART_SOLVE_ORIENTATION:
                return zh ? "选择无陀螺仪数据时重建解法的朝向基准。" : "Choose the base orientation for solve reconstruction without gyroscope data.";
            case SettingAdapter.ST_SMART_SCRAMBLE_PROGRESS:
                return zh ? "选择智能魔方打乱过程中进度文字的显示样式。" : "Choose how smart-cube scramble progress is displayed.";
            case SettingAdapter.ST_SMART_LAYOUT:
                return zh ? "选择计时页智能魔方预览的布局：默认或大屏居中。" : "Choose smart-cube preview layout: default or immersive centred on large screens.";
            case SettingAdapter.ST_SMART_SOLVE_METHOD:
                return zh ? "选择智能魔方解法重建使用的分段体系（CFOP 或 Roux）。" : "Choose CFOP or Roux segmentation for smart-cube reconstruction.";
            case SettingAdapter.ST_SMART_TRAINING_ORIENTATION:
                return zh ? "设置 CFOP / Roux 专项训练使用的展示朝向。" : "Set the display orientation used by specialised CFOP/Roux training.";
            case SettingAdapter.ST_SMART_CUBE_SIZE:
                return zh ? "调整默认布局下智能魔方预览的大小。" : "Resize the smart-cube preview in the default layout.";
            case SettingAdapter.ST_SMART_AUTO_GYRO_CALIBRATION:
                return zh ? "打乱接近完成时自动校准陀螺仪姿态基准。" : "Automatically calibrate gyroscope orientation as the scramble nears completion.";
            case SettingAdapter.ST_SCR_FONT:
                return zh ? "调整公式（打乱公式）文字的显示字号，长公式会自动缩小适配。" : "Resize scramble formula text; long formulas auto-shrink to fit.";
            case SettingAdapter.ST_MONO_SCRAMBLE:
                return zh ? "原版开关：用等宽字体显示公式，便于对齐转动记号。若已在上方单独选择公式字体，则以单独选择为准。" : "Original switch for monospace formulas. An explicit formula typeface chosen above takes priority.";
            case SettingAdapter.ST_SHOW_SCRAMBLE:
                return zh ? "在计时页显示当前打乱对应的魔方状态图片（3D 预览开启时按对应布局显示）。" : "Show the cube-state image for the current scramble (or the 3D preview when enabled).";
            case SettingAdapter.ST_IMAGE_SIZE:
                return zh ? "调整打乱状态图的大小。" : "Resize the scramble state image.";
            case SettingAdapter.ST_PROMPT_TO_SAVE:
                return zh ? "成绩出现后询问确认保存、加罚或删除。" : "Ask whether to save, penalise or delete a finished solve.";
            case SettingAdapter.ST_AVG1_TYPE:
            case SettingAdapter.ST_AVG2_TYPE:
                return zh ? "选择滚动统计采用平均（去头尾）还是算术平均。" : "Choose trimmed average or mean for rolling statistics.";
            case SettingAdapter.ST_AVG1_LEN:
            case SettingAdapter.ST_AVG2_LEN:
                return zh ? "设置滚动统计包含的成绩数量。" : "Set how many solves a rolling statistic covers.";
            case SettingAdapter.ST_SELECT_SESSION:
                return zh ? "自动跟随魔方类型切换对应的成绩分组。" : "Automatically follow the puzzle type when changing sessions.";
            case SettingAdapter.ST_SOLVE_333:
                return zh ? "打开三阶魔方求解工具。" : "Open the 3x3 cube solver tool.";
            case SettingAdapter.ST_SOLVE_SQ1:
                return zh ? "选择 SQ1 复形/求解提示选项。" : "Choose SQ1 shape/solver hints.";
            case SettingAdapter.ST_SOLVE_222:
                return zh ? "打开二阶魔方求解工具。" : "Open the 2x2 cube solver tool.";
            case SettingAdapter.ST_SOLVE_PYR:
                return zh ? "选择金字塔魔方求解提示的层数。" : "Choose which Pyraminx solver hints to show.";
            case SettingAdapter.ST_DEFAULT_ORIENTATION:
                return zh ? "设置打乱公式使用的默认持握朝向，例如白底蓝前；打乱和相关求解提示都会跟随。"
                        : "Set the default holding orientation for scrambles (for example white bottom, blue front). Scrambles and solver hints follow it.";
            case SettingAdapter.ST_SCHEME_NNN:
            case SettingAdapter.ST_SCHEME_PYR:
            case SettingAdapter.ST_SCHEME_SQ1:
            case SettingAdapter.ST_SCHEME_SKEWB:
            case SettingAdapter.ST_MEGA_SCHEME:
                return zh ? "调整该种魔方的贴纸配色，便于看清打乱与状态图。" : "Adjust sticker colours for this puzzle to make scramble diagrams clearer.";
            case SettingAdapter.ST_BACKGROUND_COLOR:
                return zh ? "选择经典模式的纯色背景。选定后会自动关闭动漫主题并使用所选背景色；动漫主题自带渐变背景。" : "Pick a solid classic background colour. Choosing one switches off the anime backdrop; Glow themes paint their own gradient.";
            case SettingAdapter.ST_TEXT_COLOR:
                return zh ? "设置界面通用文字颜色（浅色/深色模式各一份）。计时器与公式如已单独设色，以各自设置为准。" : "Set the general interface text colour for light/dark mode. Explicit timer or formula colours take priority.";
            case SettingAdapter.ST_BACKGROUND_IMAGE:
                return zh ? "选择本地图片并裁切取景作为背景。调整过程不会修改原图，可随时重新取景或清除。" : "Choose and frame a local image as the background without modifying the original. You can reframe or clear it later.";
            case SettingAdapter.ST_SHOW_BACKGROUND_IMAGE:
                return zh ? "显示或隐藏媒体背景（图片/视频）。关闭后回到动漫主题或纯色背景。" : "Show or hide the image/video background. Off returns to the anime theme or solid colour.";
            case SettingAdapter.ST_OPACITY:
                return zh ? "调整媒体背景的不透明度；对图片和视频均生效，35% 以下更能看清前景文字。" : "Media background opacity, applying to both images and video. Lower values keep foreground text clearer.";
            case SettingAdapter.ST_BEST_TIME_COLOR:
                return zh ? "设置成绩列表中最快单次的强调色。" : "Accent colour for the best single in the results list.";
            case SettingAdapter.ST_WORST_TIME_COLOR:
                return zh ? "设置成绩列表中最慢单次的强调色。" : "Accent colour for the worst single in the results list.";
            case SettingAdapter.ST_BEST_AVERAGE_COLOR:
                return zh ? "设置成绩列表中最佳平均的强调色。" : "Accent colour for the best average in the results list.";
            case SettingAdapter.ST_GESTURE_LEFT:
            case SettingAdapter.ST_GESTURE_RIGHT:
            case SettingAdapter.ST_GESTURE_UP:
            case SettingAdapter.ST_GESTURE_DOWN:
                return zh ? "自定义计时准备状态下向该方向滑动时执行的操作。" : "Choose the action performed when swiping in this direction while the timer is ready.";
            case SettingAdapter.ST_SCREEN_ON:
                return zh ? "计时期间保持屏幕常亮。" : "Keep the screen awake while timing.";
            case SettingAdapter.ST_VIBRATE:
                return zh ? "选择开始、停止或分段时的震动反馈方式。" : "Choose when vibration feedback fires for start, stop or splits.";
            case SettingAdapter.ST_VIBRATE_TIME:
                return zh ? "选择单次震动持续时间。" : "Choose how long each vibration lasts.";
            case SettingAdapter.ST_SCREEN_ORIENTATION:
                return zh ? "锁定或跟随屏幕方向。" : "Lock or follow screen orientation.";
            case SettingAdapter.ST_APP_LANGUAGE:
                return zh ? "切换应用界面语言：跟随系统、English、简体中文或繁體中文。" : "Switch the interface language.";
            case SettingAdapter.ST_NAVIGATION_POSITION:
                return zh ? "选择“计时/成绩/设置”导航栏在顶部还是底部显示。" : "Place the Timer/Results/Settings navigation at the top or bottom.";
            case SettingAdapter.ST_EG_SCRAMBLE:
                return zh ? "选择 EG 打乱的提示集合与 COLL/EG 子项。" : "Select which EG scramble hints to generate.";
            default:
                return zh ? "此设置用于调整 DCTimer 的对应行为，点击该行即可打开选项。" : "This option adjusts the corresponding DCTimer behaviour; tap the row to open it.";
        }
    }
}
