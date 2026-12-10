/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/photos/media/PhotosMediaAndDcimPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room KazeXor Camera, DCIM & Local Media patches

package app.zaxor.patches.photos.media

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.photos.settings.photosSettingsMenuPatch
import app.zaxor.patches.photos.shared.GuardOutcome
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_MEDIA_DCIM
import app.zaxor.patches.photos.shared.PhotosConstants.COMPATIBILITY_PHOTOS
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_FILE
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_PREFIX
import app.zaxor.patches.photos.shared.PhotosConstants.HOOKS_CLASS
import app.zaxor.patches.photos.shared.PhotosFeatureId
import app.zaxor.patches.photos.shared.PhotosPatchKernel
import app.zaxor.patches.photos.shared.ensurePhotosDcimHooked
import app.zaxor.patches.photos.shared.markPhotosFeatureApplied
import app.zaxor.patches.photos.shared.photosContainsIntLiteral
import app.zaxor.patches.photos.shared.photosContainsMethodCall
import app.zaxor.patches.photos.shared.photosContainsString
import app.zaxor.patches.photos.shared.photosHasString
import app.zaxor.patches.photos.shared.photosLocalRegisterCount
import app.zaxor.patches.photos.shared.photosMethodsUsing
import app.zaxor.patches.photos.shared.photosMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction51l
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val LEGACY_200_MIB_BYTES = 200L * 1024L * 1024L
private const val EXTENDED_10_GIB_BYTES = 10L * 1024L * 1024L * 1024L
private val SKIP_SIZE_CAP_PREFIXES = listOf(
    "Lapp/zaxor/extension/", "Lkotlin/", "Lkotlinx/", "Landroidx/", "Landroid/",
    "Lcom/google/common/", "Lokhttp3/", "Lorg/", "Ldalvik/", "Ljava/",
)

private val SQLITE_RAW_QUERY_OVERLOADS = setOf(
    "Landroid/database/sqlite/SQLiteDatabase;->rawQuery(Ljava/lang/String;[Ljava/lang/String;)Landroid/database/Cursor;",
    "Landroid/database/sqlite/SQLiteDatabase;->rawQuery(Ljava/lang/String;[Ljava/lang/String;Landroid/os/CancellationSignal;)Landroid/database/Cursor;",
    "Landroid/database/sqlite/SQLiteDatabase;->rawQueryWithFactory(Landroid/database/sqlite/SQLiteDatabase\$CursorFactory;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;)Landroid/database/Cursor;",
    "Landroid/database/sqlite/SQLiteDatabase;->rawQueryWithFactory(Landroid/database/sqlite/SQLiteDatabase\$CursorFactory;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;Landroid/os/CancellationSignal;)Landroid/database/Cursor;",
)

// ---------------------------------------------------------------------------
// 1. Only DCIM/Camera counts as Camera
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosOnlyRealCameraDcimPatch = patch(
    name = "Only DCIM/Camera counts as Camera",
    description = "Restricts automatic Camera-roll classification to DCIM/Camera so screenshots and other DCIM subfolders can be backed up selectively (live toggleable in Photos X0R).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_MEDIA_DCIM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.ONLY_REAL_CAMERA_DCIM)
        ensurePhotosDcimHooked()
    }
}

// ---------------------------------------------------------------------------
// 2. Enable DCIM folders backup control
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosEnableDcimBackupControlPatch = patch(
    name = "Granular DCIM subfolder backup toggles",
    description = "Unlocks individual cloud backup toggles for Camera and every other DCIM subfolder (opt-in; live toggleable in Photos X0R).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_MEDIA_DCIM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.ENABLE_DCIM_BACKUP_CONTROL)
        ensurePhotosDcimHooked()
    }
}

// ---------------------------------------------------------------------------
// 3. Fix DCIM folder classification
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosFixDcimClassificationPatch = patch(
    name = "Accurate DCIM folder media classification",
    description = "Filters forced LocalMedia inCameraFolder flags for full manual DCIM folder backup control (opt-in; live toggleable in Photos X0R).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_MEDIA_DCIM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.FIX_DCIM_CLASSIFICATION)

        val candidates = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (!cls.photosHasString("Missing required properties:") || !cls.photosHasString(" inCameraFolder")) {
                return@classDefForEach
            }
            for (m in cls.methods) {
                if (m.returnType == "V" &&
                    m.parameterTypes.map(CharSequence::toString) == listOf("Z") &&
                    m.photosContainsIntLiteral(32)
                ) {
                    candidates += cls.type to m.name
                }
            }
        }
        val (ownerType, setterName) = candidates.firstOrNull()
            ?: throw PatchException("Photos: LocalMedia inCameraFolder bitmask setter not found.")
        val mutSetter = mutableClassDefBy(ownerType).methods.first {
            it.name == setterName && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Z")
        }
        val boolParamReg = if (AccessFlags.STATIC.isSet(mutSetter.accessFlags)) "p0" else "p1"
        mutSetter.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { $boolParamReg .. $boolParamReg }, $HOOKS_CLASS->filterInCameraFolderFlag(Z)Z
                move-result $boolParamReg
            """.trimIndent(),
        )
    }
}

// ---------------------------------------------------------------------------
// 4. Independent local media scanner
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosIndependentMediaScannerPatch = patch(
    name = "Independent local media scanner",
    description = "Relaxes ContentResolverWrapper local read permission bottlenecks so Google Photos reliably indexes local media folders without root (live toggleable in Photos X0R).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_MEDIA_DCIM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.INDEPENDENT_MEDIA_SCANNER)

        val guardMethods = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val isResolverWrapper = cls.photosHasString("ContentResolverWrapper") &&
                (cls.photosHasString("cannot query without read permission: %s") ||
                    cls.methods.any { it.photosContainsMethodCall("Landroid/content/Context;", "getContentResolver") })
            if (!isResolverWrapper) return@classDefForEach
            for (m in cls.methods) {
                if (m.returnType == "Z" &&
                    AccessFlags.PRIVATE.isSet(m.accessFlags) &&
                    m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/net/Uri;") &&
                    !m.photosContainsString("android.permission.WRITE_EXTERNAL_STORAGE")
                ) {
                    guardMethods += cls.type to m.name
                }
            }
        }
        if (guardMethods.isEmpty()) {
            throw PatchException("Photos: ContentResolverWrapper local read permission guard not found.")
        }
        for ((ownerType, methodName) in guardMethods) {
            val mutGuard = mutableClassDefBy(ownerType).methods.first {
                it.name == methodName && it.returnType == "Z" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/net/Uri;")
            }
            PhotosPatchKernel.prependFeatureGuard(
                mutGuard,
                "shouldRelaxLocalMediaReadGuard",
                GuardOutcome.RETURN_TRUE,
                "kazexor_photos_stock_crw",
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 5. Lift 200 MiB local file cap
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosLift200MbMediaCapPatch = patch(
    name = "Lift 200 MiB local file cap",
    description = "Raises legacy 200 MiB (209,715,200 B) client-side file size limits to 10 GiB so large 4K/60fps local videos back up smoothly without hitting legacy size caps.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_MEDIA_DCIM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.LIFT_200MB_MEDIA_CAP)

        val ownerTypes = mutableListOf<String>()
        classDefForEach { cls ->
            if (SKIP_SIZE_CAP_PREFIXES.any { cls.type.startsWith(it) }) return@classDefForEach
            val containsCap = cls.methods.any { m ->
                m.implementation?.instructions?.any {
                    it is WideLiteralInstruction && it.wideLiteral == LEGACY_200_MIB_BYTES
                } == true
            }
            if (containsCap) ownerTypes += cls.type
        }
        for (ownerType in ownerTypes) {
            val mutCls = mutableClassDefBy(ownerType)
            for (m in mutCls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices) {
                    val insn = insns[i]
                    if (insn !is WideLiteralInstruction || insn.wideLiteral != LEGACY_200_MIB_BYTES) continue
                    val reg = (insn as? OneRegisterInstruction)?.registerA ?: continue
                    val feedsSizeCompare = (i + 1 until minOf(insns.size, i + 8)).any { j ->
                        insns[j].opcode in setOf(
                            Opcode.CMP_LONG,
                            Opcode.RETURN_WIDE,
                            Opcode.SPUT_WIDE,
                            Opcode.IPUT_WIDE,
                        )
                    }
                    if (feedsSizeCompare) {
                        m.replaceInstruction(i, BuilderInstruction51l(Opcode.CONST_WIDE, reg, EXTENDED_10_GIB_BYTES))
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 6. Upload photos only (skip video files during cloud backup)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosUploadPhotosOnlyPatch = patch(
    name = "Upload photos only",
    description = "Adds the 'Upload photos only' toggle inside Photos X0R to skip video uploads during cloud backup while keeping photo backup active.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_MEDIA_DCIM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.UPLOAD_PHOTOS_ONLY)

        // Strictly scope video-skip guards to backup/upload queue classes so local video playback is never touched.
        val index = photosMethodsUsing(setOf("BackupQueue", "BackupUpload", "backup_item"))
        val videoPredicates = (
            index["BackupQueue"].orEmpty() +
                index["BackupUpload"].orEmpty() +
                index["backup_item"].orEmpty()
            )
            .filter {
                it.method.returnType == "Z" &&
                    it.method.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
            }
            .distinctBy { it.type to it.method.name }
        for (hit in videoPredicates.take(4)) {
            val mut = photosMutable(hit)
            if (mut.photosLocalRegisterCount() < 1) continue
            val argReg = if (AccessFlags.STATIC.isSet(mut.accessFlags)) "p0" else "p1"
            mut.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { $argReg .. $argReg }, $HOOKS_CLASS->shouldSkipVideoBackup(Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :kazexor_photos_allow_video_backup
                    const/4 v0, 0x0
                    return v0
                """.trimIndent(),
                ExternalLabel("kazexor_photos_allow_video_backup", mut.getInstruction(0)),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 7. Timeline folder filter (per-folder allowlist / blocklist + clean-room SQL tokenizer)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosTimelineFolderFilterPatch = patch(
    name = "Timeline folder filter",
    description = "Adds per-folder allowlist/blocklist filtering powered by KazeXor's SQLite lexical tokenizer rewriter to control which device folders appear in the main Photos timeline.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_MEDIA_DCIM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.TIMELINE_FOLDER_FILTER)

        val index = photosMethodsUsing(setOf("bucket_display_name"))
        val folderPredicates = index["bucket_display_name"].orEmpty()
            .filter {
                it.method.returnType == "Z" &&
                    it.method.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
            }
            .distinctBy { it.type to it.method.name }
        for (hit in folderPredicates.take(4)) {
            val mut = photosMutable(hit)
            if (mut.photosLocalRegisterCount() < 1) continue
            val argReg = if (AccessFlags.STATIC.isSet(mut.accessFlags)) "p0" else "p1"
            mut.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { $argReg .. $argReg }, $HOOKS_CLASS->shouldShowFolderInTimeline(Ljava/lang/String;)Z
                    move-result v0
                    if-nez v0, :kazexor_photos_allow_timeline_folder
                    const/4 v0, 0x0
                    return v0
                """.trimIndent(),
                ExternalLabel("kazexor_photos_allow_timeline_folder", mut.getInstruction(0)),
            )
        }

        // Intercept assembled SQL queries at SQLiteDatabase.rawQuery/rawQueryWithFactory boundaries
        val queryOwners = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX) || cls.type.startsWith("Landroidx/")) return@classDefForEach
            val invokesRawQuery = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.toString() in SQLITE_RAW_QUERY_OVERLOADS
                } == true
            }
            if (invokesRawQuery) queryOwners += cls.type
        }
        var rewrittenCallSites = 0
        for (ownerType in queryOwners) {
            val mutCls = mutableClassDefBy(ownerType)
            for (mut in mutCls.methods) {
                val insns = mut.implementation?.instructions?.toList() ?: continue
                for (idx in insns.indices.reversed()) {
                    val insn = insns[idx]
                    if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    val descriptor = ref.toString()
                    if (descriptor !in SQLITE_RAW_QUERY_OVERLOADS) continue

                    val sqlParamIdx = if (ref.name == "rawQueryWithFactory") 2 else 1
                    val argRegs: List<Int>
                    val restoredInvoke: String
                    if (insn.opcode == Opcode.INVOKE_VIRTUAL && insn is FiveRegisterInstruction) {
                        argRegs = listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG)
                            .take(insn.registerCount)
                        restoredInvoke = "invoke-virtual { ${argRegs.joinToString(", ") { "v$it" }} }, $descriptor"
                    } else if (insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE && insn is RegisterRangeInstruction) {
                        argRegs = (insn.startRegister until insn.startRegister + insn.registerCount).toList()
                        restoredInvoke = "invoke-virtual/range { v${insn.startRegister} .. v${insn.startRegister + insn.registerCount - 1} }, $descriptor"
                    } else {
                        continue
                    }
                    if (sqlParamIdx >= argRegs.size) continue
                    val sqlReg = argRegs[sqlParamIdx]
                    if (sqlReg > 255) continue
                    if (argRegs.withIndex().any { (pos, reg) -> pos != sqlParamIdx && reg == sqlReg }) continue

                    mut.replaceInstruction(
                        idx,
                        "invoke-static/range { v$sqlReg .. v$sqlReg }, $HOOKS_CLASS->rewriteTimelineSql(Ljava/lang/String;)Ljava/lang/String;",
                    )
                    mut.addInstructions(idx + 1, "move-result-object v$sqlReg\n$restoredInvoke")
                    rewrittenCallSites++
                }
            }
        }
        if (rewrittenCallSites == 0) {
            throw PatchException("Photos: Zero SQLiteDatabase rawQuery/rawQueryWithFactory call sites matched.")
        }
    }
}

// ---------------------------------------------------------------------------
// 8. Local Duplicate Photo Size/Hash Inspector (Scoped Storage Read-Only)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosDuplicateHashScannerPatch = patch(
    name = "Local duplicate photo size/hash inspector",
    description = "Performs a read-only Scoped Storage MediaStore scan grouping exact byte-size and SHA-256 photo duplicates locally to estimate reclaimable storage without root or broad file permissions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_MEDIA_DCIM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.PHOTOS_DUPLICATE_HASH_SCANNER)
    }
}
