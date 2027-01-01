package com.dolomitebyte.alpine.lint;

import com.android.tools.lint.client.api.IssueRegistry;
import com.android.tools.lint.client.api.Vendor;
import com.android.tools.lint.detector.api.ApiKt;
import com.android.tools.lint.detector.api.Issue;
import java.util.Arrays;
import java.util.List;

public final class AlpineShellIssueRegistry extends IssueRegistry {
    @Override
    public List<Issue> getIssues() {
        return Arrays.asList(
                ForbiddenShellChromeDetector.ISSUE,
                ForbiddenPermissionBannerDetector.ISSUE
        );
    }

    @Override
    public int getApi() {
        return ApiKt.CURRENT_API;
    }

    @Override
    public Vendor getVendor() {
        return new Vendor("DolomiteByte");
    }
}
