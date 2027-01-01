package com.dolomitebyte.alpine.lint;

import com.android.tools.lint.client.api.UElementHandler;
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
import org.jetbrains.uast.UElement;
import org.jetbrains.uast.UMethod;

/** Reminder permission UI must use AlpineReminderPermissionCard. */
public final class ForbiddenPermissionBannerDetector extends Detector implements SourceCodeScanner {
    private static final List<String> FORBIDDEN_CALLS = Arrays.asList(
            "AlpinePermissionBanner",
            "ReminderPermissionCard",
            "DeliveryHintCard"
    );
    private static final List<String> FORBIDDEN_DECLARATIONS = Arrays.asList(
            "ReminderPermissionCard",
            "DeliveryHintCard",
            "PermissionBanner"
    );

    public static final Issue ISSUE = Issue.create(
            "AlpineReminderPermissionCard",
            "Reminder permission UI must use AlpineReminderPermissionCard",
            "Apps must show reminder permissions with AlpineReminderPermissionCard. App-owned permission banners are not allowed.",
            Category.CORRECTNESS,
            9,
            Severity.ERROR,
            new Implementation(ForbiddenPermissionBannerDetector.class, Scope.JAVA_FILE_SCOPE)
    );

    @Override
    public List<String> getApplicableMethodNames() {
        return FORBIDDEN_CALLS;
    }

    @Override
    public void visitMethodCall(JavaContext context, UCallExpression node, PsiMethod method) {
        if (!isAppSource(context)) return;
        context.report(
                ISSUE,
                node,
                context.getLocation(node),
                "Use AlpineReminderPermissionCard instead of " + method.getName() + "."
        );
    }

    @Override
    public List<Class<? extends UElement>> getApplicableUastTypes() {
        return Arrays.<Class<? extends UElement>>asList(UMethod.class);
    }

    @Override
    public UElementHandler createUastHandler(JavaContext context) {
        return new UElementHandler() {
            @Override
            public void visitMethod(UMethod node) {
                if (!isAppSource(context)) return;
                String name = node.getName();
                if (FORBIDDEN_DECLARATIONS.contains(name)) {
                    context.report(
                            ISSUE,
                            node,
                            context.getLocation(node),
                            "Use AlpineReminderPermissionCard instead of an app-owned " + name + "."
                    );
                }
            }
        };
    }

    private static boolean isAppSource(JavaContext context) {
        String path = context.file.getPath().replace('\\', '/');
        return path.contains("/app/src/main/") && !path.contains("/alpine/");
    }
}
