package com.dolomitebyte.alpine.lint;

import com.android.tools.lint.detector.api.Category;
import com.android.tools.lint.detector.api.Detector;
import com.android.tools.lint.detector.api.Implementation;
import com.android.tools.lint.detector.api.Issue;
import com.android.tools.lint.detector.api.JavaContext;
import com.android.tools.lint.detector.api.Scope;
import com.android.tools.lint.detector.api.Severity;
import com.android.tools.lint.detector.api.SourceCodeScanner;
import com.intellij.psi.PsiMethod;
import java.util.Arrays;
import java.util.List;
import org.jetbrains.uast.UCallExpression;

/** App modules must use AlpineAppShell instead of assembling chrome themselves. */
public final class ForbiddenShellChromeDetector extends Detector implements SourceCodeScanner {
    private static final List<String> FORBIDDEN = Arrays.asList(
            "TopAppBar",
            "CenterAlignedTopAppBar",
            "NavigationBar",
            "BottomAppBar",
            "ModalNavigationDrawer",
            "AdView"
    );

    public static final Issue ISSUE = Issue.create(
            "AlpineShellChrome",
            "App chrome must come from AlpineAppShell",
            "Top bars, tab bars, drawers, banners, settings, backup, and more apps belong to AlpineAppShell.",
            Category.CORRECTNESS,
            9,
            Severity.ERROR,
            new Implementation(ForbiddenShellChromeDetector.class, Scope.JAVA_FILE_SCOPE)
    );

    @Override
    public List<String> getApplicableMethodNames() {
        return FORBIDDEN;
    }

    @Override
    public void visitMethodCall(JavaContext context, UCallExpression node, PsiMethod method) {
        String path = context.file.getPath();
        if (path.contains("/alpine/") || !path.contains("/app/src/main/") || path.contains("/ads/")) {
            return;
        }
        context.report(
                ISSUE,
                node,
                context.getLocation(node),
                "Use AlpineAppShell instead of " + method.getName() + "."
        );
    }
}
