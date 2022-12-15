(ns aoc.y2022.d14-test
  (:require [aoc.util :as u]
            [aoc.y2022.d14 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2022 14 "example"))

(def input (u/input 2022 14))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 24
                      input 592))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 93
                      input 30367))
