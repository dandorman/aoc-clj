(ns aoc.y2020.d06-test
  (:require [aoc.y2020.d06 :refer [part-1 part-2]]
            [clojure.java.io :as io]
            [clojure.test :refer [deftest is testing]]))

(def example-input "abc\n\na\nb\nc\n\nab\nac\n\na\na\na\na\n\nb")

(deftest part-1-test
  (testing "example input"
    (is (= 11 (part-1 example-input))))
  (testing "input file"
    (is (= 6161 (part-1 (slurp (io/resource "2020/day-06.txt")))))))

(deftest part-2-test
  (testing "example input"
    (is (= 6 (part-2 example-input))))
  (testing "input file"
    (is (= 2971 (part-2 (slurp (io/resource "2020/day-06.txt")))))))
