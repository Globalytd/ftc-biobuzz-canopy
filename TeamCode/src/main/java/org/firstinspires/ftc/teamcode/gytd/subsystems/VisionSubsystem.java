package org.firstinspires.ftc.teamcode.gytd.subsystems;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLStatus;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.gytd.hardware.HardwareConstants;
import org.firstinspires.ftc.teamcode.gytd.vision.HiveAprilTags;

/**
 * Provides on-demand access to the Limelight 3A. Pipelines are configured on the camera.
 * @author Daniel Musigire
 * @author Katriel Nakiberu
 */
public class VisionSubsystem {
    private final HardwareMap hardwareMap;
    private Limelight3A limelight;
    private boolean enabled;

    public VisionSubsystem(HardwareMap hardwareMap) {
        this.hardwareMap = hardwareMap;
    }

    /** Look up the camera only when vision is actually needed. */
    public void enable() {
        if (!enabled) {
            if (limelight == null) {
                limelight = hardwareMap.get(Limelight3A.class, HardwareConstants.LIMELIGHT_NAME);
            }
            limelight.start();
            enabled = true;
        }
    }

    public void disable() {
        if (enabled) {
            limelight.stop();
            enabled = false;
        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    public boolean isConnected() {
        return enabled && limelight.isConnected();
    }

    /** Request a camera pipeline slot; true means the request was accepted, not that it is active yet. */
    public boolean switchPipeline(int index) {
        if (!enabled) {
            throw new IllegalStateException("Enable vision before switching pipelines");
        }
        if (index < 0 || index > 9) {
            throw new IllegalArgumentException("Limelight pipeline index must be between 0 and 9");
        }
        return limelight.pipelineSwitch(index);
    }

    /** Returns the SDK result, which may be invalid or stale; callers must check both. */
    public LLResult getLatestResult() {
        return enabled ? limelight.getLatestResult() : null;
    }

    /** Classifies an AprilTag ID independently of camera connection or result freshness. */
    public HiveAprilTags.Hive getHiveForTag(int tagId) {
        return HiveAprilTags.findHive(tagId);
    }

    public LLStatus getLimelightStatus() {
        return enabled ? limelight.getStatus() : null;
    }

    public String getStatus() {
        if (!enabled) {
            return "disabled";
        }
        return isConnected() ? "connected" : "waiting for Limelight";
    }

    public void shutdown() {
        disable();
    }
}
