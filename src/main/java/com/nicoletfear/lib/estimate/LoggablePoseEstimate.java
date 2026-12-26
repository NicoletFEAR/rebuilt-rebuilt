package com.nicoletfear.lib.estimate;

import org.littletonrobotics.junction.LogTable;
import org.littletonrobotics.junction.inputs.LoggableInputs;
import org.wpilib.drivers.vision.limelight.PoseEstimate;
import org.wpilib.drivers.vision.limelight.PoseEstimateType;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.linalg.VecBuilder;

public class LoggablePoseEstimate extends PoseEstimate implements LoggableInputs {

    public LoggablePoseEstimate() {
        super();
    }

    /**
     * Creates a copy of an existing PoseEstimate.
     *
     * @param other the PoseEstimate to copy
     */
    public LoggablePoseEstimate(PoseEstimate other) {
        super();

        pose = other.pose;
        timestampSeconds = other.timestampSeconds;
        latencyMillis = other.latencyMillis;
        reportedTagCount = other.reportedTagCount;
        fieldedTagCount = other.fieldedTagCount;
        tagSpanMeters = other.tagSpanMeters;
        avgTagDistanceMeters = other.avgTagDistanceMeters;
        avgTagAreaPercent = other.avgTagAreaPercent;

        stdDevs = VecBuilder.fill(other.stdDevs.get(0, 0), other.stdDevs.get(1, 0), other.stdDevs.get(2, 0));

        reportedStdDevs = other.reportedStdDevs.clone();
        rawFiducials = other.rawFiducials.clone();
        type = other.type;
        frameIndex = other.frameIndex;
        rejectionFlags = other.rejectionFlags;
    }

    /**
     * Writes the pose estimate data to the AdvantageKit log.
     *
     * @param table the LogTable to write the data to
     */
    @Override
    public void toLog(LogTable table) {
        table.put("PoseX", pose.getX());
        table.put("PoseY", pose.getY());
        table.put("PoseRotation", pose.getRotation().getRadians());

        table.put("TimestampSeconds", timestampSeconds);
        table.put("LatencyMillis", latencyMillis);

        table.put("ReportedTagCount", reportedTagCount);
        table.put("FieldedTagCount", fieldedTagCount);

        table.put("TagSpanMeters", tagSpanMeters);
        table.put("AvgTagDistanceMeters", avgTagDistanceMeters);
        table.put("AvgTagAreaPercent", avgTagAreaPercent);

        table.put("StdDevs", new double[] {stdDevs.get(0, 0), stdDevs.get(1, 0), stdDevs.get(2, 0)});

        table.put("ReportedStdDevs", reportedStdDevs);

        table.put("Type", type.name());
        table.put("FrameIndex", frameIndex);
        table.put("RejectionFlags", rejectionFlags);
    }

    /**
     * Restores the pose estimate data from an AdvantageKit log.
     *
     * @param table the LogTable to read the data from
     */
    @Override
    public void fromLog(LogTable table) {
        pose = new Pose2d(
                table.get("PoseX", pose.getX()),
                table.get("PoseY", pose.getY()),
                new Rotation2d(table.get("PoseRotation", pose.getRotation().getRadians())));

        timestampSeconds = table.get("TimestampSeconds", timestampSeconds);
        latencyMillis = table.get("LatencyMillis", latencyMillis);

        reportedTagCount = table.get("ReportedTagCount", reportedTagCount);
        fieldedTagCount = table.get("FieldedTagCount", fieldedTagCount);

        tagSpanMeters = table.get("TagSpanMeters", tagSpanMeters);
        avgTagDistanceMeters = table.get("AvgTagDistanceMeters", avgTagDistanceMeters);
        avgTagAreaPercent = table.get("AvgTagAreaPercent", avgTagAreaPercent);

        double[] deviations =
                table.get("StdDevs", new double[] {stdDevs.get(0, 0), stdDevs.get(1, 0), stdDevs.get(2, 0)});

        stdDevs = VecBuilder.fill(deviations[0], deviations[1], deviations[2]);

        reportedStdDevs = table.get("ReportedStdDevs", reportedStdDevs);

        type = PoseEstimateType.valueOf(table.get("Type", type.name()));
        frameIndex = table.get("FrameIndex", frameIndex);
        rejectionFlags = table.get("RejectionFlags", rejectionFlags);
    }
}
