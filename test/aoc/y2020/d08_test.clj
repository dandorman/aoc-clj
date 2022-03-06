(ns aoc.y2020.d08-test
  (:require [aoc.y2020.d08 :refer [part-1 part-2]]
            [aoc.y2020.test-utils :refer [resource-lines]]
            [clojure.test :refer :all]))

(def example-input ["nop +0"
                    "acc +1"
                    "jmp +4"
                    "acc +3"
                    "jmp -3"
                    "acc -99"
                    "acc +1"
                    "jmp -4"
                    "acc +6"])

(deftest part-1-test
  (testing "example input"
    (is (= 5 (part-1 example-input))))
  (testing "real input"
    (is (= 1832 (part-1 (resource-lines "day-08.txt"))))))

(deftest part-2-test
  (testing "example input"
    (is (= 8 (part-2 example-input))))
  (testing "real input"
    (is (= 662 (part-2 (resource-lines "day-08.txt"))))))
