package dpla.api.v2.search.mappings

import dpla.api.v2.search.mappings.PssJsonFormats._
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import spray.json._

class SinglePssMappingTest extends AnyWordSpec with Matchers
  with JsonFieldReader {

  private val itemId = "4c7e92ad902233f6740d89459d2c4005"
  private val heroId = "1c549571e42e1f4202a950a3abea8d22"
  private val sourcesUrl = "https://dp.la/primary-source-sets/sources/"

  // One set as ElasticSearch returns it. Its three sources hold the three
  // values a source's dplaItemId can have: an ID, null (checked, and there is
  // no DPLA item), and nothing at all.
  private val esPssSet: String =
    s"""{
       |  "hits": {
       |    "total": {"value": 1, "relation": "eq"},
       |    "hits": [{
       |      "_source": {
       |        "@id": "https://dp.la/primary-source-sets/sets/space-race",
       |        "name": "Space Race",
       |        "repImageDplaItemId": "$heroId",
       |        "hasPart": [
       |          {"@id": "${sourcesUrl}1", "disambiguatingDescription": "source",
       |           "name": "With an item", "dplaItemId": "$itemId"},
       |          {"@id": "${sourcesUrl}2", "disambiguatingDescription": "source",
       |           "name": "Without an item", "dplaItemId": null},
       |          {"@id": "${sourcesUrl}3", "disambiguatingDescription": "source",
       |           "name": "Never recorded"}
       |        ]
       |      }
       |    }]
       |  }
       |}""".stripMargin

  private val pssSet: JsObject =
    esPssSet.parseJson.convertTo[PssSet].toJson.asJsObject

  private def source(n: Int): JsObject =
    readObjectArray(pssSet, "hasPart")
      .find(part => readString(part, "@id").contains(sourcesUrl + n))
      .get

  "a single pss set" should {
    "map every source" in {
      readObjectArray(pssSet, "hasPart").size shouldEqual 3
    }

    "map a source's dplaItemId as stored" in {
      readString(source(1), "dplaItemId") should contain(itemId)
    }

    "keep a null dplaItemId for a source that has no DPLA item" in {
      source(2).fields.get("dplaItemId") should contain(JsNull)
    }

    "leave dplaItemId out of a source that never had one" in {
      source(3).fields.keySet should not contain "dplaItemId"
    }

    "map the DPLA item its hero image shows" in {
      readString(pssSet, "repImageDplaItemId") should contain(heroId)
    }
  }

  "a single pss source" should {
    "keep its dplaItemId when written on its own" in {
      val part = source(1).convertTo[PssPart]
      part.dplaItemId should contain(Some(itemId))
      readString(part.toJson.asJsObject, "dplaItemId") should contain(itemId)
    }

    "keep a null dplaItemId when written on its own" in {
      val part = source(2).convertTo[PssPart]
      part.dplaItemId should contain(None)
      part.toJson.asJsObject.fields.get("dplaItemId") should contain(JsNull)
    }
  }
}
