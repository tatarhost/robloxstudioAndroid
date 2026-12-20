#!/usr/bin/env python3
"""Apply StudioBox-specific startup behavior to the LGPL Winlator engine checkout."""
from pathlib import Path

main = Path("app/src/main/java/com/winlator/MainActivity.java")
shortcuts = Path("app/src/main/java/com/winlator/ShortcutsFragment.java")

m = main.read_text()
old = 'boolean showShortcutsFirst = preferences.getBoolean("show_shortcuts_first", false);'
new = 'boolean showShortcutsFirst = preferences.getBoolean("show_shortcuts_first", true);'
if old not in m:
    raise SystemExit("MainActivity startup preference anchor not found")
m = m.replace(old, new, 1)
main.write_text(m)

s = shortcuts.read_text()
if "private boolean studioAutoLaunchAttempted;" not in s:
    anchor = "public class ShortcutsFragment extends BaseFileManagerFragment<Shortcut> {"
    if anchor not in s:
        raise SystemExit("ShortcutsFragment class anchor not found")
    s = s.replace(anchor, anchor + "\n    private boolean studioAutoLaunchAttempted;", 1)

old = """        recyclerView.setAdapter(new ShortcutsAdapter(shortcuts));
        emptyTextView.setVisibility(shortcuts.isEmpty() ? View.VISIBLE : View.GONE);"""
new = """        recyclerView.setAdapter(new ShortcutsAdapter(shortcuts));
        emptyTextView.setVisibility(shortcuts.isEmpty() ? View.VISIBLE : View.GONE);

        // StudioBox: launch the user's own Roblox Studio shortcut automatically.
        // The Windows executable is never bundled or downloaded by this project.
        if (!studioAutoLaunchAttempted) {
            studioAutoLaunchAttempted = true;
            for (Shortcut shortcut : shortcuts) {
                String candidate = (shortcut.name + " " + shortcut.file.getName())
                    .toLowerCase(java.util.Locale.ROOT);
                boolean isRobloxStudio = candidate.contains("robloxstudio")
                    || (candidate.contains("roblox") && candidate.contains("studio"));
                if (isRobloxStudio && !shortcut.file.isDirectory()) {
                    Intent launchIntent = new Intent(requireActivity(), XServerDisplayActivity.class);
                    launchIntent.putExtra("container_id", shortcut.container.id);
                    launchIntent.putExtra("shortcut_path", shortcut.file.getPath());
                    startActivity(launchIntent);
                    break;
                }
            }
        }"""
if old not in s:
    raise SystemExit("ShortcutsFragment refresh anchor not found")
s = s.replace(old, new, 1)
shortcuts.write_text(s)
