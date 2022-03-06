(ns aoc.y2020.d10-test
  (:require [aoc.y2020.d10 :refer [part-1 part-2]]
            [aoc.y2020.test-utils :refer [resource-lines]]
            [clojure.test :refer :all]))

(deftest part-1-test
  (testing "example input"
    (are [output input] (= output (part-1 input))
         35 [16 10 15 5 1 11 7 19 6 12 4]
         220 [28 33 18 42 31 14 46 20 48 47 24 23 49 45 19 38 39 11 1 32 25 35 8 17 7 9 4 2 34 10 3]))
  (testing "input"
    (is (= 1856 (part-1 (map #(Long/parseLong %) (resource-lines "day-10.txt")))))))

(deftest part-2-test
  (testing "example input")
    (are [output input] (= output (part-2 input))
         8 [16 10 15 5 1 11 7 19 6 12 4]
         19208 [28 33 18 42 31 14 46 20 48 47 24 23 49 45 19 38 39 11 1 32 25 35 8 17 7 9 4 2 34 10 3])
  (testing "input"
    (is (= 2314037239808 (part-2 (map #(Long/parseLong %) (resource-lines "day-10.txt")))))))
