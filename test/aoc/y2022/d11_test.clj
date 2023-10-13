(ns aoc.y2022.d11-test
  (:require [aoc.util :as u]
            [aoc.y2022.d11 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2022 11 "example"))

(def input (u/input 2022 11))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 10605
                      input 118674))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 2713310158
                      input 32333418600))
