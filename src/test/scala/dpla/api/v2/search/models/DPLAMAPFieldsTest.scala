package dpla.api.v2.search.models

import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class DPLAMAPFieldsTest extends AnyWordSpec with Matchers {

  class DPLAMAPFieldsTester extends DPLAMAPFields
  val tester = new DPLAMAPFieldsTester

  "DplaMapFieldsTest" should {
    "map DPLA MAP fields to ElasticSearch fields" in {
      val dataFields = tester.allDataFields
      val expected = tester.fields.map(_.elasticSearchDefault)
      val mapped = dataFields.flatMap(tester.getElasticSearchField)
      mapped should contain allElementsOf expected
    }

    "map DPLA MAP fields to exact match ElasticSearch fields" in {
      val dplaFields = Seq(
        "isShownAt",
        "object",
        "provider.@id",
        "provider.name",
        "sourceResource.description",
        "sourceResource.format",
        "sourceResource.language.name",
        "sourceResource.publisher",
        "sourceResource.subject.name",
        "sourceResource.subtitle",
        "sourceResource.title"
      )
      val expected = Seq(
        "isShownAt",
        "object",
        "provider.@id",
        "provider.name.not_analyzed",
        "sourceResource.description",
        "sourceResource.format",
        "sourceResource.language.name.not_analyzed",
        "sourceResource.publisher.not_analyzed",
        "sourceResource.subject.name.not_analyzed",
        "sourceResource.subtitle.not_analyzed",
        "sourceResource.title.not_analyzed"
      )
      val mapped = dplaFields.flatMap(tester.getElasticSearchExactMatchField)
      mapped should contain allElementsOf expected
    }

    "sort titles on admin.sortTitle and other fields on their not-analyzed field" in {
      tester.getElasticSearchSortField("sourceResource.title") shouldBe Some("admin.sortTitle")
      tester.hasDedicatedSortField("sourceResource.title") shouldBe true
      tester.getElasticSearchSortField("dataProvider.name") shouldBe Some("dataProvider.name.not_analyzed")
      tester.hasDedicatedSortField("dataProvider.name") shouldBe false
    }

    "have exact match for each facetable field" in {
      val exactMatch = tester.fields.filter(_.elasticSearchNotAnalyzed.nonEmpty)
      val facetable = tester.fields.filter(_.facetable)
      exactMatch should contain allElementsOf facetable
    }

    "have exact match for each sortable field" in {
      val exactMatch = tester.fields.filter(_.elasticSearchNotAnalyzed.nonEmpty)
      val sortable = tester.fields.filter(_.sortable)
      exactMatch should contain allElementsOf sortable
    }
  }
}
