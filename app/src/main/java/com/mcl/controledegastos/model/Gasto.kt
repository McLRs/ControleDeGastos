package com.mcl.controledegastos.model

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import java.time.LocalDate

enum class CategoriaGasto(val rotulo: String) {
    ALIMENTACAO("Alimentação"),
    TRANSPORTE("Transporte"),
    MORADIA("Moradia"),
    LAZER("Lazer"),
    SAUDE("Saúde"),
    OUTROS("Outros")
}

enum class FormaPagamento(val rotulo: String) {
    DINHEIRO("Dinheiro"),
    CARTAO_CREDITO("Cartão de crédito"),
    CARTAO_DEBITO("Cartão de débito"),
    PIX("Pix")
}

/**
 * Um gasto. É imutável (só val): pra mudar alguma coisa usa copy().
 *
 * - valorEmCentavos: guardo em centavos (Long) e não em Double pra não ter
 *   erro de arredondamento nas contas (0.1 + 0.2 em Double não dá 0.3).
 * - observacao: opcional, null quando a pessoa não escreveu nada.
 * - parcelaAtual / totalParcelas: null quando a compra é à vista.
 *
 * O @Serializable deixa o kotlinx.serialization transformar o gasto em JSON
 * e de volta (é assim que os gastos são salvos no celular).
 */
@Serializable
data class Gasto(
    val id: String,
    val descricao: String,
    val categoria: CategoriaGasto,
    val valorEmCentavos: Long,
    @Serializable(with = LocalDateSerializer::class)
    val data: LocalDate,
    val formaPagamento: FormaPagamento,
    val observacao: String? = null,
    val parcelaAtual: Int? = null,
    val totalParcelas: Int? = null
) {
    val parcelado: Boolean
        get() = (totalParcelas ?: 1) > 1

    /** Texto tipo "Parcela 2 de 3", ou null se for à vista. */
    val textoParcela: String?
        get() {
            val atual = parcelaAtual ?: return null
            val total = totalParcelas ?: return null
            return if (total > 1) "Parcela $atual de $total" else null
        }
}

/**
 * O kotlinx.serialization não sabe converter LocalDate sozinho,
 * então ensino ele: no JSON a data vira texto no formato "2026-12-07".
 */
object LocalDateSerializer : KSerializer<LocalDate> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("LocalDate", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: LocalDate) {
        encoder.encodeString(value.toString())
    }

    override fun deserialize(decoder: Decoder): LocalDate =
        LocalDate.parse(decoder.decodeString())
}
