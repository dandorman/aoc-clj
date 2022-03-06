(ns aoc.y2020.d09-test
  (:require [aoc.y2020.d09 :refer [part-1 part-2]]
            [aoc.y2020.test-utils :refer [resource-lines]]
            [clojure.test :refer :all]))

(def example-input [35 20 15 25 47 40 62 55 65 95 102 117 150 182 127 219 299 277 309 576])

(def input (map #(Long/parseLong %) (resource-lines "day-09.txt")))

(deftest part-1-test
  (testing "example input"
    (is (= 127 (part-1 example-input 5))))
  (testing "input"
    (is (= 144381670 (part-1 input 25)))))

(deftest part-2-test
  (testing "example input"
    (is (= 62 (part-2 example-input 127))))
  (testing "input"
    (is (= 20532569 (part-2 input 144381670)))))
