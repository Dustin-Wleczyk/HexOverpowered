package io.yukkuric.hexop
import net.minecraft.world.entity.ai.attributes.Attribute
import net.minecraft.core.Holder
import net.neoforged.neoforge.registries.DeferredRegister
object HexOPAttributes {
 @JvmField val REGISTER=DeferredRegister.create(net.minecraft.core.registries.Registries.ATTRIBUTE,HexOverpowered.MOD_ID)
 @JvmStatic val INIT_MEDIA_MARKER = -1919810.0
 private fun make(id:String,default:()->Double)=REGISTER.register(id,java.util.function.Supplier { DynamicAttr("hexoverpowered.attr.$id",default).setSyncable(true) })
 @JvmStatic val PERSONAL_MEDIA:Holder<Attribute> = make("personal_media"){INIT_MEDIA_MARKER}
 @JvmStatic val PERSONAL_MEDIA_MAX:Holder<Attribute> = make("personal_media_max"){HexOPConfig.PersonalMediaMax().toDouble()}
 @JvmStatic val PERSONAL_MEDIA_REGEN:Holder<Attribute> = make("personal_media_regen"){HexOPConfig.PersonalMediaRegenStep().toDouble()}
 @JvmStatic fun getAll()=listOf(PERSONAL_MEDIA,PERSONAL_MEDIA_MAX,PERSONAL_MEDIA_REGEN)
 @JvmStatic fun applyDefaultValues(entity:net.minecraft.world.entity.Entity,level:net.minecraft.world.level.Level){if(level.isClientSide||entity !is net.minecraft.server.level.ServerPlayer)return;for(attr in getAll()){if(attr==PERSONAL_MEDIA)continue;entity.getAttribute(attr)?.baseValue=attr.value().defaultValue}}
 class DynamicAttr(id:String,private val default:()->Double):Attribute(id,114514.0){override fun getDefaultValue()=try{default()}catch(e:Throwable){super.getDefaultValue()}}
}
