package dpla.api.v2.search.mappings

import dpla.api.v2.search.mappings.JsonFormatsHelper.filterIfEmpty
import dpla.api.v2.search.models.PssFields
import org.slf4j.LoggerFactory
import spray.json._

/**
 * These formats are used for parsing ElasticSearch responses and mapping them
 * to Primary Source Sets output.
 */
object PssJsonFormats extends JsonFieldReader
  with PssFields {

  private val log = LoggerFactory.getLogger(getClass)

  implicit object PssSourceFormat extends RootJsonFormat[PssPart] {
    def read(json: JsValue): PssPart = {
      val root = json.asJsObject

      PssPart(
        `@context` = readObject(root, "@context"),
        `@id` = readString(root, "@id"),
        `@type` = readString(root, "@type"),
        `dct:created` = readString(root, "dct:created"),
        `dct:modified` = readString(root, "dct:modified"),
        author = readObjectArray(root, "author"),
        dateCreated = readString(root, "dateCreated"),
        dateModified = readString(root, "dateModified"),
        disambiguatingDescription = readString(root, "disambiguatingDescription"),
        dplaItemId = readNullableString(root, "dplaItemId"),
        hasPart = readObjectArray(root, "hasPart"),
        isPartOf = readObject(root, "isPartOf"),
        isRelatedTo = readObjectArray(root, "isRelatedTo"),
        mainEntity = readObjectArray(root, "mainEntity"),
        name = readString(root, "name"),
        repImageUrl = readString(root, "repImageUrl"),
        text = readString(root, "text"),
        thumbnailUrl = readString(root, "thumbnailUrl")
      )
    }

    def write(pssPart: PssPart): JsValue = {
      val fields = filterIfEmpty(JsObject(
        "@context" -> pssPart.`@context`.toJson,
        "@id" -> pssPart.`@id`.toJson,
        "@type" -> pssPart.`@type`.toJson,
        "dct:created" -> pssPart.`dct:created`.toJson,
        "dct:modified" -> pssPart.`dct:modified`.toJson,
        "author" -> pssPart.author.toJson,
        "dateCreated" -> pssPart.dateCreated.toJson,
        "dateModified" -> pssPart.dateModified.toJson,
        "disambiguatingDescription" -> pssPart.disambiguatingDescription.toJson,
        "hasPart" -> pssPart.hasPart.toJson,
        "isPartOf" -> pssPart.isPartOf.toJson,
        "isRelatedTo" -> pssPart.isRelatedTo.toJson,
        "name" -> pssPart.name.toJson,
        "mainEntity" -> pssPart.mainEntity.toJson,
        "repImageUrl" -> pssPart.repImageUrl.toJson,
        "text" -> pssPart.text.toJson,
        "thumbnailUrl" -> pssPart.thumbnailUrl.toJson
      )).fields
      // Added after filterIfEmpty, which drops nulls: a null dplaItemId means
      // "no DPLA item" and must reach the client.
      JsObject(fields ++ pssPart.dplaItemId.map(id => "dplaItemId" -> id.toJson))
    }

    // Absent stays None; null becomes Some(None); a string, Some(Some(value))
    private def readNullableString(root: JsObject, field: String): Option[Option[String]] =
      root.fields.get(field).map {
        case JsNull => None
        case _ => readString(root, field)
      }
  }

  implicit object PssSetFormat extends RootJsonFormat[PssSet] {
    def read(json: JsValue): PssSet = {
      val root = json.asJsObject

      val set: Option[JsObject] = readObjectArray(root, "hits", "hits")
        .headOption
        .flatMap(hit => readObject(hit, "_source"))

      set match {
        case Some(set) =>
          PssSet(
            `@context` = readObject(set, "@context"),
            `@id` = readString(set, "@id"),
            `@type` = readString(set, "@type"),
            `dct:created` = readString(set, "dct:created"),
            `dct:modified` = readString(set, "dct:modified"),
            `dct:type` = readString(set, "dct:type"),
            about = readObjectArray(set, "about"),
            accessibilityControl = readStringArray(set, "accessibilityControl"),
            accessibilityFeature = readStringArray(set, "accessbilityFeature"), // typo in source data
            accessibilityHazard = readStringArray(set, "accessibilityHazard"),
            author = readObjectArray(set, "author"),
            dateCreated = readString(set, "dateCreated"),
            dateModified = readString(set, "dateModified"),
            description = readString(set, "description"),
            educationalAlignment = readObjectArray(set, "educationalAlignment"),
            hasPart = readObjectArray(set, "hasPart").map(_.toJson.convertTo[PssPart]),
            inLanguage = readObjectArray(set, "inLanguage"),
            isRelatedTo = readObjectArray(set, "isRelatedTo"),
            learningResourceType = readString(set, "learningResourceType"),
            license = readString(set, "license"),
            name = readString(set, "name"),
            publisher = readObject(set, "publisher"),
            repImageUrl = readString(set, "repImageUrl"),
            repImageDplaItemId = readString(set, "repImageDplaItemId"),
            thumbnailUrl = readString(set, "thumbnailUrl"),
            typicalAgeRange = readString(set, "typicalAgeRange")
          )
        case None =>
          throw new SearchResultNotFoundException("PSS set not found in ElasticSearch response.")
      }
    }

    def write(pssSet: PssSet): JsValue = {
      JsObject(
        "@context" -> pssSet.`@context`.toJson,
        "@id" -> pssSet.`@id`.toJson,
        "@type" -> pssSet.`@type`.toJson,
        "dct:created" -> pssSet.`dct:created`.toJson,
        "dct:modified" -> pssSet.`dct:modified`.toJson,
        "dct:type" -> pssSet.`dct:type`.toJson,
        "about" -> pssSet.about.toJson,
        "accessibilityControl" -> pssSet.accessibilityControl.toJson,
        "accessibilityFeature" -> pssSet.accessibilityFeature.toJson,
        "accessibilityHazard" -> pssSet.accessibilityHazard.toJson,
        "author" -> pssSet.author.toJson,
        "dateCreated" -> pssSet.dateCreated.toJson,
        "dateModified" -> pssSet.dateModified.toJson,
        "description" -> pssSet.description.toJson,
        "educationalAlignment" -> pssSet.educationalAlignment.toJson,
        "hasPart" -> pssSet.hasPart.toJson,
        "inLanguage" -> pssSet.inLanguage.toJson,
        "isRelatedTo" -> pssSet.isRelatedTo.toJson,
        "learningResourceType" -> pssSet.learningResourceType.toJson,
        "license" -> pssSet.license.toJson,
        "name" -> pssSet.name.toJson,
        "publisher" -> pssSet.publisher.toJson,
        "repImageUrl" -> pssSet.repImageUrl.toJson,
        "repImageDplaItemId" -> pssSet.repImageDplaItemId.toJson,
        "thumbnailUrl" -> pssSet.thumbnailUrl.toJson,
        "typicalAgeRange" -> pssSet.typicalAgeRange.toJson
      ).toJson
    }
  }

  implicit object PssSetListFormat extends RootJsonFormat[PssSetList] {

    def read(json: JsValue): PssSetList = {
      val root = json.asJsObject

      // Warn on partial results — partial results are silently returned otherwise
      if (log.isWarnEnabled) {
        if (readBoolean(root, "timed_out").contains(true))
          log.warn("ES query timed out — PSS results may be partial")
        readInt(root, "_shards", "failed").foreach { n =>
          if (n > 0) log.warn(s"ES query had $n failed shard(s) — PSS results may be partial")
        }
      }

      PssSetList(
        `@context` = readObjectArray(root, "hits", "hits").headOption.map { hit =>
          readObject(hit, "_source", "@context").getOrElse(JsObject()).toJson
        },
        numberOfItems = readInt(root, "hits", "total", "value"),
        hasPart = Seq(), // TODO add facets
        itemListElement = readObjectArray(root, "hits", "hits").map {
          hit => readObject(hit, "_source").getOrElse(JsObject()).toJson
        }
      )
    }

    def write(pssDocList: PssSetList): JsValue =
      JsObject(
        "@context" -> pssDocList.`@context`.toJson,
        "@type" -> "ItemList".toJson,
        // TODO url?
        "numberOfItems" -> pssDocList.numberOfItems.toJson,
        "hasPart" -> pssDocList.hasPart.toJson,
        "itemListElement" -> pssDocList.itemListElement.toJson
      ).toJson
  }
}
