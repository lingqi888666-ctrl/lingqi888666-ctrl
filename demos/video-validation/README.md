# 视频高光预测校验

这里收录复赛交付中的输出校验脚本。它检查视频 ID、目标画幅、帧序和裁剪框边界。附带一段合成视频及两条预测，可在普通 CPU 上验证输出格式。

```sh
python -m pip install -r requirements.txt
python validate_predictions.py --index sample/index.json --video-dir sample --predictions sample/predictions.jsonl
```

成功时会打印 `VALID: 1 videos, 2 frame predictions`。每个 `bboxes` 记录由左上角坐标及宽度组成，高度按目标宽高比计算。这个样例演示校验步骤，竞赛模型推理和训练流程见[项目说明](../../projects/ai-robotics.md#video-highlights)。
