// extensions/photos/src/test/java/app/zaxor/extension/photos/PhotosSqlTokenizerRewriterTest.java
// Java / JUnit 4 / Dedicated clean-room SQLite lexical tokenizer & parenthesis-depth timeline rewriter tests

package app.zaxor.extension.photos;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PhotosSqlTokenizerRewriterTest {

    @Test
    public void lexerPreservesQuotedStringsEscapedQuotesAndComments() {
        String sql = "SELECT 'bucket_id = 99', 'it''s ok' /* local_media.bucket_id = 1 */ FROM media -- owner_package_name IN('x')\nWHERE media.is_deleted = 0";
        List<PhotosTimelineSqlRewriter.SqlToken> tokens = PhotosTimelineSqlRewriter.tokenizeSql(sql);
        assertTrue(tokens.size() > 10);
        // Must NOT falsely treat string literal or comment mentions of bucket_id as a folder query!
        assertFalse(PhotosTimelineSqlRewriter.isFolderQuery(sql));
    }

    @Test
    public void nestedNotParenthesesAreNeverInvertedWhilePositiveOwnerInIsNeutralized() {
        String sql = "SELECT * FROM media WHERE media.is_deleted = 0 "
                + "AND NOT ((media.owner_package_name IN ('com.secret.pkg'))) "
                + "AND (local_media.owner_package_name   IN   ('com.android.screenshot') OR   media.has_local = 1)";
        Set<String> custom = new HashSet<>(Arrays.asList("777888"));
        String out = PhotosTimelineSqlRewriter.rewriteTimelineSqlQuery(sql, custom);

        assertTrue(out.contains("NOT ((media.owner_package_name IN ('com.secret.pkg')))"));
        assertTrue(out.contains("0=1 AND local_media.owner_package_name   IN   ('com.android.screenshot')"));
        assertFalse(out.contains("OR   media.has_local = 1"));
    }

    @Test
    public void outerDepthZeroAnchorSkipsSubqueryIsDeletedAndPreservesCameraWhenSelected() {
        String sql = "SELECT * FROM media WHERE (SELECT COUNT(*) FROM sub WHERE media.is_deleted = 0) >= 0 "
                + "AND media.is_deleted = 0 AND local_media.in_camera_folder = 1";
        Set<String> camPlusScreenshots = new HashSet<>(Arrays.asList(
                PhotosTimelineSqlRewriter.DEFAULT_CAMERA_BUCKET_ID, "555111"
        ));
        String out = PhotosTimelineSqlRewriter.rewriteTimelineSqlQuery(sql, camPlusScreenshots);

        // Inner subquery media.is_deleted = 0 must NOT receive the top-level gate
        assertTrue(out.contains("(SELECT COUNT(*) FROM sub WHERE media.is_deleted = 0) >= 0"));
        // Outer depth-0 media.is_deleted = 0 MUST receive the top-level gate
        assertTrue(out.contains("AND media.is_deleted = 0 AND ((((media.canonical_media_key"));
        // Both Camera and custom bucket allowed
        assertTrue(out.contains("(local_media.in_camera_folder = 1 OR local_media.bucket_id IN (555111))"));
    }

    @Test
    public void irregularSpacingAndSqlCommentsDoNotBreakRewrites() {
        String sql = "SELECT * FROM media WHERE media.is_deleted=0 AND burst_media.bucket_id  IS  NULL "
                + "AND local_media.in_camera_folder=1 AND +media.is_hidden=0";
        String out = PhotosTimelineSqlRewriter.rewriteTimelineSqlQuery(sql, Collections.singleton("444222"));
        assertTrue(out.contains("burst_media.bucket_id  IS  NULL AND ((((media.canonical_media_key"));
        assertTrue(out.contains("local_media.bucket_id IN (444222)"));
        assertTrue(out.contains("(+media.is_hidden=0 OR (media.dedup_key IN"));
    }
}
