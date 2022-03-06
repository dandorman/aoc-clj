(ns aoc.y2020.d07-test
  (:require [aoc.y2020.d07 :refer [part-1 part-2]]
            [aoc.y2020.test-utils :refer [resource-lines]]
            [clojure.test :refer [deftest is testing]]))

(deftest part-1-test
  (testing "example input"
    (let [example-input ["light red bags contain 1 bright white bag, 2 muted yellow bags."
                         "dark orange bags contain 3 bright white bags, 4 muted yellow bags."
                         "bright white bags contain 1 shiny gold bag."
                         "muted yellow bags contain 2 shiny gold bags, 9 faded blue bags."
                         "shiny gold bags contain 1 dark olive bag, 2 vibrant plum bags."
                         "dark olive bags contain 3 faded blue bags, 4 dotted black bags."
                         "vibrant plum bags contain 5 faded blue bags, 6 dotted black bags."
                         "faded blue bags contain no other bags."
                         "dotted black bags contain no other bags."]]
      (is (= 4 (part-1 example-input)))))
  (testing "input file"
    (is (= 316 (part-1 (resource-lines "day-07.txt"))))))

(deftest part-2-test
  (testing "example input"
    (let [example-input ["shiny gold bags contain 2 dark red bags."
                         "dark red bags contain 2 dark orange bags."
                         "dark orange bags contain 2 dark yellow bags."
                         "dark yellow bags contain 2 dark green bags."
                         "dark green bags contain 2 dark blue bags."
                         "dark blue bags contain 2 dark violet bags."
                         "dark violet bags contain no other bags."]]
      (is (= 126 (part-2 example-input)))))
  (testing "input file"
    (is (= 11310 (part-2 (resource-lines "day-07.txt"))))))
