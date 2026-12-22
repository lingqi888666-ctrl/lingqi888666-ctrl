"""Check every AIC submission record against the local video metadata."""

from __future__ import annotations

import argparse
import json
import math
from pathlib import Path

import cv2


def validate(index_path: Path, video_dir: Path, predictions_path: Path) -> tuple[int, int]:
    index = json.loads(index_path.read_text(encoding="utf-8"))
    expected = {str(item["video_id"]): item["targetRatioWH"] for item in index}
    records = [json.loads(line) for line in predictions_path.read_text(encoding="utf-8").splitlines() if line]
    ids = [str(record["video_id"]) for record in records]
    if len(ids) != len(expected) or len(set(ids)) != len(ids) or set(ids) != set(expected):
        raise ValueError(f"Expected {len(expected)} unique videos, got {len(ids)} records")

    total = 0
    for record in records:
        video_id = str(record["video_id"])
        ratio = expected[video_id]
        if record.get("targetRatioWH") != ratio:
            raise ValueError(f"Incorrect target ratio for {video_id}")
        cap = cv2.VideoCapture(str(video_dir / f"{video_id}.mp4"))
        if not cap.isOpened():
            raise ValueError(f"Missing video {video_id}")
        n = int(cap.get(cv2.CAP_PROP_FRAME_COUNT))
        width = int(cap.get(cv2.CAP_PROP_FRAME_WIDTH))
        height = int(cap.get(cv2.CAP_PROP_FRAME_HEIGHT))
        cap.release()
        last_frame = -1
        for pred in record["predictions"]:
            frame = pred["frame"]
            box = pred["bboxes"]
            if not isinstance(frame, int) or not last_frame < frame < n:
                raise ValueError(f"Invalid or duplicate frame in {video_id}: {frame}")
            last_frame = frame
            if len(box) != 3 or any(not isinstance(v, int) for v in box):
                raise ValueError(f"Invalid bbox type in {video_id}: {box}")
            x, y, w = box
            h = w * ratio[1] / ratio[0]
            if not all(math.isfinite(v) for v in (x, y, w, h)):
                raise ValueError(f"Non-finite bbox in {video_id}")
            if x < 0 or y < 0 or w <= 0 or x + w > width or y + h > height + 1e-7:
                raise ValueError(f"Out-of-bounds bbox in {video_id}: {box}")
            total += 1
    return len(records), total


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--index", type=Path, required=True)
    parser.add_argument("--video-dir", type=Path, required=True)
    parser.add_argument("--predictions", type=Path, required=True)
    args = parser.parse_args()
    videos, predictions = validate(args.index, args.video_dir, args.predictions)
    print(f"VALID: {videos} videos, {predictions} frame predictions")


if __name__ == "__main__":
    main()
