(ns aoc.y2022.d10-test
  (:require [aoc.util :as u]
            [aoc.y2022.d10 :refer [part-1]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2022 10 "example"))

(def input (u/input 2022 10))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 13140
                      input 13920))
