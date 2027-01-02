# 多方块结构动画

[球闪的部件声明](../src/main/java/com/Nxer/TwistSpaceTechnology/common/machine/balllightning/BallParts.java) 是已接入的例子。声明放在双端都能加载的代码里，实际收放由服务端负责，网格与材质只在客户端创建。部件使用机器已有的格子类型。只绘制虚拟模型时可以直接使用渲染回调。

## 先声明需要动画的格子

下面的最小例子使用方块中心坐标，把两个铁块作为转子，中央玻璃改由自定义效果代替，顶部玻璃留在原位。

```java
import static com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureParts.overlay;
import static com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureParts.replace;
import static com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureParts.rigid;

import java.util.Arrays;
import java.util.Collections;

import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureBlockStorage;
import com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureBlockStorage.Material;
import com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureParts;
import com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureParts.Pos;

final class Rotor {
    static final StructureParts<Pos> LAYOUT = new StructureParts<>(p -> p,
        rigid("rotor", Arrays.asList(new Pos(-3, 1, 0), new Pos(3, 1, 0)), 0, 1, 0),
        replace("chamber", Collections.singletonList(new Pos(0, 1, 0))),
        overlay("lamp", Collections.singletonList(new Pos(0, 2, 0))));

    final StructureBlockStorage storage = new StructureBlockStorage();

    boolean collect(World world, Pos owner) {
        return storage.collect(world, owner, p -> owner.offset(p.x(), p.y(), p.z()), LAYOUT,
            p -> Material.of(p.x() == 0 ? Blocks.glass : Blocks.iron_block, 0));
    }
}
```

示例固定朝向，宿主仍需接入下文的检查、存档和拆机回调。实际机器用原始格子里的材质与等级解析方块。按布局版本和等级复用定义，每台机器单独持有一份 `StructureBlockStorage`。

| 声明 | 服务端 | 客户端 |
| --- | --- | --- |
| `rigid` | 收起原方块 | 每个刚性部件一个网格。枢轴支持半格，旋转轴和时间由机器决定 |
| `replace` | 收起原方块 | 自行绘制球膜等替代几何 |
| `overlay` | 保留原方块 | 只绘制附加层。可指定与其他部件相同的绘制原点 |

同一格不能分到多个部件。多层发光由同一部件的样式实现。`layout.candidates` 表示允许移走的格子，`storage.at(local)` 表示确实移走的材料。只有原地简单方块、物品与方块 metadata 对应且没有方块实体的材料适用。仓口、库存、带 NBT 或特殊拆除副作用的方块留在原位。

## 主机或固定接收器只选一个保管方

参考 [BallRingStorage](../src/main/java/com/Nxer/TwistSpaceTechnology/common/machine/balllightning/BallRingStorage.java) 和 [BallStructure](../src/main/java/com/Nxer/TwistSpaceTechnology/common/machine/balllightning/BallStructure.java)。

1. 在实际服务端世界成型并确认渲染锚点可用后，调用 `collect(world, drop, toWorld, layout, materials)`。`drop` 是退料所在的世界方块坐标，`toWorld` 必须是稳定的一对一变换。完整收存成功才向客户端发布对应等级。升级可传入包含原布局的更大布局。收存失败后仍可能有待还原的材料，保留并保存记录。
2. 用 `ManagedStructureElement.of(physical, ownership, onChecked)` 包装会腾空的格子。`ownership` 按收存时的原点和朝向反算局部坐标，在本机有效记录上查询。`onChecked` 补上原检查会更新的等级、计数和限制。提示和材料清单沿用实体方块，建造跳过已托管格。
3. 宿主存档调用 `storage.write(tag)` 和 `storage.read(tag)`，另存原点、朝向与材料变体。每次状态变化后标记宿主已修改。读取后用 `matches(layout, materials)` 校验有效布局，无法匹配时先恢复旧材料。只同步画面所需的参数，保留完整材料记录在服务端。
4. 关闭总渲染或结构失效时调用 `restore(world, drop, toWorld)`。有剩余记录时由原保管方继续重试。暂停旋转、隐藏图层、普通区块卸载都不等于拆机。
5. 最后一个保管方消失前调用 `detach(world, drop, toWorld)`。GT 主机可在 `onBlockDestroyed` 调用并在 `onRemoval` 兜底，普通接收器在 `breakBlock` 移除方块实体前调用。若接收器仍在，拆主机时它只需恢复。清理临时渲染锚点时核对归属。

已加载的空位优先还原。占位时保留外来方块，按堆栈确认退料。拆除时仅把未结记录移交给当前维度的 `TSTStructureRecovery`。每 20 tick 最多检查 32 批，实际处理最多 4 批，每批不超过 256 格且位于同一区块。未加载的区块等待自然加载，新机器不能先把待恢复格收走。无需自行注册第二个 tick 处理器。

普通存档重载能继续处理待办。维度数据和区块分开写盘，不能保证断电时跨文件原子提交。第三方事件若接管物品后仍返回生成失败，需要专门适配，避免重复退料。

## 客户端按部件绘制

参考 [BallLightningMesh](../src/main/java/com/Nxer/TwistSpaceTechnology/client/render/BallLightningMesh.java) 与 [BallLightningRenderer](../src/main/java/com/Nxer/TwistSpaceTechnology/client/render/BallLightningRenderer.java)。

- 实现 `StructureRenderMesh.Style<C>` 的 `block` 和 `meta`。默认绘制普通底层。附加层需在 `icon(..., accent)` 中为 `accent == true` 返回纹理。玻璃或全亮材质可覆盖 `hidden`、`connected` 和 `shade`。固定外壳可在构建前通过 `includeNeighbor` 参与遮面，互相运动的部件保持独立。
- 每个渲染器持有一个 `StructureRenderMesh.Cache<K, C>`，渲染帧开始时调用 `beginFrame(nanos)`。`get(key, () -> new StructureRenderMesh<>(layout, id, style))` 返回空表示尚未构建完。键覆盖布局、部件和材质变体。角度、亮度和机器坐标不需要进入静态网格键。
- 将模型矩阵移到部件枢轴，应用旋转后按通道调用 `drawBase()` 和 `drawAccent()`。网格已经减去局部枢轴及半格。图集重载调用 `cache.clear()`。勿在全局缓存中持有世界或主机对象。
- 每帧共享 `(double) world.getTotalWorldTime() + partialTicks`。有限渲染包围盒覆盖全部合法姿态和等级，额外核对最远距离、低头看底座、玻璃遮挡和重进区块。

## 验证

运行 `./gradlew test --tests '*StructureBlockStorageTest' --tests '*StructurePartsTest' --tests '*BallLightningTest'`。涉及新布局时逐格核对托管、外壳和独立转轴。实机覆盖原位被占、先拆主机、先拆接收器、跨区块卸载后重进，以及在原址重建。
