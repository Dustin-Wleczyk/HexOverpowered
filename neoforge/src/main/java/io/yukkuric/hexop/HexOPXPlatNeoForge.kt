package io.yukkuric.hexop
import io.yukkuric.hexop.helpers.attack.EntityHealthAccessors
import io.yukkuric.hexop.helpers.attack.IEntityHealthAccessor
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.neoforged.neoforge.entity.PartEntity
class HexOPXPlatNeoForge:HexOPXPlat() {
 companion object {
  object PART_ENTITY:IEntityHealthAccessor<PartEntity<*>> {
   override fun validate(target:Entity)=target is PartEntity<*>
   override fun getHealth(target:PartEntity<*>)=EntityHealthAccessors.getHealth(target.parent)
   override fun setHealth(target:PartEntity<*>,newHealth:Float,caster:LivingEntity?)=EntityHealthAccessors.setHealth(target.parent,newHealth,caster)
  }
  @JvmStatic fun init(){EntityHealthAccessors.AddSub(PART_ENTITY)}
 }
}
