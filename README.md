# GD656MotionHUD

Minecraft 1.20.1 / Forge 客户端模组：让 HUD 跟随视角轻微移动，营造战地风格的动态沉浸感。

## 功能

- 视角转动时，HUD 整体产生小幅偏移；停止转动后按阻尼平滑回正。
- 偏移量按帧时间做阻尼计算，不同帧率下手感一致，并对齐 GUI 像素避免抖动。
- 偏移幅度、回正速度、灵敏度均可调，也可用游戏内指令实时修改。

## 环境

- Minecraft 1.20.1
- Forge 47.x
- 仅客户端安装即可，无需服务端

## 配置项

| 配置项 | 默认值 | 范围 | 说明 |
| --- | --- | --- | --- |
| maxOffset | 25.0 | 0 ~ 50 | 最大 HUD 偏移（像素） |
| damping | 0.25 | 0.1 ~ 1.0 | 阻尼系数，越小回正越快 |
| sensitivity | 0.1 | 0.01 ~ 1.0 | 灵敏度，越大偏移越明显 |

配置文件位于 `.minecraft/config/gd656motionhud-client.toml`。

## 指令

```
/gd656motionhud config list
/gd656motionhud config edit <maxOffset|damping|sensitivity> <value>
/gd656motionhud config reset
```

## 构建

需要 JDK 17：

```
./gradlew build
```

产物位于 `build/libs/`。

## 许可证

本项目基于 [MIT License](LICENSE) 开源。
