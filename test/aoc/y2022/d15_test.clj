(ns aoc.y2022.d15-test
  (:require [aoc.util :as u]
            [aoc.y2022.d15 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2022 15 "example"))

(def input (u/input 2022 15))

(deftest part-1-test
  (are [input n output] (= output (part-1 input n))
                        example-input 10 26
                        input 2000000 5870800))

#_(deftest part-2-test
    (are [input output] (= output (part-2 input))
                        example-input 0
                        input 0))
